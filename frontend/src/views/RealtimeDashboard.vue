<template>
  <div class="page">
    <div class="surface-card control-card">
      <div class="control-title">数据模拟器</div>
      <div class="control-form">
        <div class="control-group">
          <span class="control-label">历史数据</span>
          <el-input-number v-model="seedForm.students" :min="100" :max="10000" :step="100" />
          <span class="unit">学生</span>
          <el-input-number v-model="seedForm.devices" :min="10" :max="1000" :step="10" />
          <span class="unit">设备</span>
          <el-input-number v-model="seedForm.reservations" :min="10000" :max="1000000" :step="10000" />
          <span class="unit">预约</span>
          <el-button type="primary" :loading="seeding" @click="doSeed">生成</el-button>
        </div>
        <el-divider direction="vertical" />
        <div class="control-group">
          <span class="control-label">实时模拟</span>
          <el-input-number v-model="qps" :min="1" :max="200" />
          <span class="unit">条/秒</span>
          <el-button type="success" :disabled="overview.simulating" @click="doStart">启动</el-button>
          <el-button type="danger" :disabled="!overview.simulating" @click="doStop">停止</el-button>
          <el-tag :type="overview.simulating ? 'success' : 'info'" effect="dark">
            {{ overview.simulating ? '模拟运行中' : '已停止' }}
          </el-tag>
        </div>
      </div>
    </div>

    <div class="stat-grid">
      <div class="stat-card">
        <div class="stat-icon" style="background:#eef2ff">📅</div>
        <div class="stat-body">
          <div class="stat-value">{{ fmtNum(overview.totalReservations) }}</div>
          <div class="stat-label">累计预约</div>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon" style="background:#ecfdf5">👥</div>
        <div class="stat-body">
          <div class="stat-value">{{ fmtNum(overview.totalStudents) }}</div>
          <div class="stat-label">学生数</div>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon" style="background:#e0f2fe">📦</div>
        <div class="stat-body">
          <div class="stat-value">{{ fmtNum(overview.totalDevices) }}</div>
          <div class="stat-label">设备数</div>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon" style="background:#fff7ed">📊</div>
        <div class="stat-body">
          <div class="stat-value">{{ fmtNum(overview.todayReservations) }}</div>
          <div class="stat-label">今日预约</div>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon" style="background:#fef2f2">⚡</div>
        <div class="stat-body">
          <div class="stat-value pulse">{{ fmtNum(overview.lastMinute) }}</div>
          <div class="stat-label">最近 1 分钟</div>
        </div>
      </div>
    </div>

    <div class="chart-grid">
      <div class="surface-card chart-card">
        <div class="chart-title">实时预约趋势（最近 60 分钟）</div>
        <div ref="trendChart" class="chart"></div>
      </div>
      <div class="surface-card chart-card">
        <div class="chart-title">设备热度 Top10</div>
        <div ref="deviceChart" class="chart"></div>
      </div>
    </div>

    <div class="surface-card flow-card">
      <div class="chart-title">实时预约流水</div>
      <el-table :data="flow" height="320" size="small">
        <el-table-column prop="id" label="ID" width="90" />
        <el-table-column prop="deviceName" label="设备" min-width="160" />
        <el-table-column prop="studentName" label="学生" width="110" />
        <el-table-column label="使用时间" min-width="170">
          <template #default="{ row }">{{ fmtTime(row.startTime) }}</template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="statusType(row.status)" size="small">{{ statusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="提交时间" width="170">
          <template #default="{ row }">{{ fmtTime(row.createTime) }}</template>
        </el-table-column>
      </el-table>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onBeforeUnmount } from 'vue'
import { ElMessage } from 'element-plus'
import * as echarts from 'echarts'
import {
  getRealtimeOverview,
  getRealtimeTrend,
  getDeviceHot,
  getFlow,
  seedData,
  startSimulator,
  stopSimulator
} from '../api/realtime'

const overview = ref({})
const flow = ref([])
const trendChart = ref()
const deviceChart = ref()
const seeding = ref(false)
const qps = ref(10)

const seedForm = reactive({
  students: 300,
  devices: 50,
  reservations: 100000
})

let trendInstance = null
let deviceInstance = null
let timer = null

async function load() {
  const [ov, trend, hot, flowData] = await Promise.all([
    getRealtimeOverview(),
    getRealtimeTrend(),
    getDeviceHot(),
    getFlow()
  ])
  overview.value = ov
  flow.value = flowData
  renderTrend(trend)
  renderDevice(hot)
}

function renderTrend(data) {
  if (!trendInstance) {
    trendInstance = echarts.init(trendChart.value)
  }
  trendInstance.setOption({
    tooltip: { trigger: 'axis' },
    grid: { left: 40, right: 20, top: 20, bottom: 30 },
    xAxis: { type: 'category', data: data.map((i) => i.minute), boundaryGap: false },
    yAxis: { type: 'value', minInterval: 1 },
    series: [
      {
        type: 'line',
        smooth: true,
        data: data.map((i) => i.count),
        itemStyle: { color: '#4f6ef7' },
        lineStyle: { color: '#4f6ef7', width: 3 },
        areaStyle: { color: 'rgba(79, 110, 247, 0.12)' }
      }
    ]
  })
}

function renderDevice(data) {
  if (!deviceInstance) {
    deviceInstance = echarts.init(deviceChart.value)
  }
  const sorted = [...data].reverse()
  deviceInstance.setOption({
    tooltip: { trigger: 'axis' },
    grid: { left: 90, right: 24, top: 16, bottom: 30 },
    xAxis: { type: 'value', minInterval: 1 },
    yAxis: {
      type: 'category',
      data: sorted.map((i) => i.deviceName),
      axisLabel: { fontSize: 11 }
    },
    series: [
      {
        type: 'bar',
        data: sorted.map((i) => i.count),
        barWidth: 16,
        itemStyle: { color: '#8b5cf6', borderRadius: [0, 6, 6, 0] }
      }
    ]
  })
}

async function doSeed() {
  seeding.value = true
  try {
    const res = await seedData(seedForm)
    ElMessage.success(`模拟数据生成完成，共 ${fmtNum(res.insertedReservations)} 条预约`)
    load()
  } finally {
    seeding.value = false
  }
}

async function doStart() {
  await startSimulator(qps.value)
  ElMessage.success('实时模拟已启动')
  load()
}

async function doStop() {
  await stopSimulator()
  ElMessage.success('实时模拟已停止')
  load()
}

function statusText(status) {
  return ['待审核', '已通过', '已驳回', '已取消', '已完成'][status] || '未知'
}

function statusType(status) {
  return ['warning', 'success', 'danger', 'info', 'primary'][status] || 'info'
}

function fmtTime(time) {
  if (!time) return '—'
  return time.replace('T', ' ').slice(0, 16)
}

function fmtNum(n) {
  const v = Number(n || 0)
  if (v >= 10000) {
    return (v / 10000).toFixed(1) + 'w'
  }
  return v.toLocaleString()
}

function resize() {
  trendInstance?.resize()
  deviceInstance?.resize()
}

onMounted(() => {
  load()
  timer = setInterval(load, 2000)
  window.addEventListener('resize', resize)
})

onBeforeUnmount(() => {
  clearInterval(timer)
  window.removeEventListener('resize', resize)
  trendInstance?.dispose()
  deviceInstance?.dispose()
})
</script>

<style scoped>
.page {
  display: flex;
  flex-direction: column;
  gap: 18px;
}

.control-card {
  padding: 18px 20px;
}

.control-title {
  font-size: 15px;
  font-weight: 700;
  color: #1f2937;
  margin-bottom: 14px;
}

.control-form {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 14px;
}

.control-group {
  display: flex;
  align-items: center;
  gap: 10px;
  flex-wrap: wrap;
}

.control-label {
  font-size: 13px;
  color: #4b5563;
  font-weight: 600;
}

.unit {
  font-size: 12px;
  color: #9aa3b2;
}

.stat-grid {
  display: grid;
  grid-template-columns: repeat(5, 1fr);
  gap: 16px;
}

.stat-card {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 18px;
  background: #fff;
  border-radius: 14px;
  box-shadow: 0 1px 3px rgba(17, 24, 39, 0.06);
}

.stat-icon {
  width: 46px;
  height: 46px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 21px;
  border-radius: 12px;
}

.stat-value {
  font-size: 24px;
  font-weight: 700;
  color: #1f2937;
  line-height: 1;
}

.stat-value.pulse {
  color: #ef4444;
}

.stat-label {
  margin-top: 6px;
  font-size: 12px;
  color: #8a94a6;
}

.chart-grid {
  display: grid;
  grid-template-columns: 1.4fr 1fr;
  gap: 18px;
}

.chart-card {
  padding: 18px 20px;
}

.chart-title {
  font-size: 15px;
  font-weight: 700;
  color: #1f2937;
  margin-bottom: 10px;
}

.chart {
  height: 300px;
}

.flow-card {
  padding: 18px 20px;
}

@media (max-width: 1400px) {
  .stat-grid {
    grid-template-columns: repeat(3, 1fr);
  }
  .chart-grid {
    grid-template-columns: 1fr;
  }
}
</style>

