<template>
  <div class="page">
    <div class="stat-grid">
      <div v-for="item in cards" :key="item.label" class="stat-card">
        <div class="stat-icon" :style="{ background: item.bg }">{{ item.icon }}</div>
        <div class="stat-body">
          <div class="stat-value">{{ item.value }}</div>
          <div class="stat-label">{{ item.label }}</div>
        </div>
      </div>
    </div>

    <div class="chart-grid">
      <div class="surface-card chart-card">
        <div class="chart-title">设备预约量 Top5</div>
        <div ref="deviceChart" class="chart"></div>
      </div>
      <div class="surface-card chart-card">
        <div class="chart-title">近 7 天预约趋势</div>
        <div ref="trendChart" class="chart"></div>
      </div>
      <div class="surface-card chart-card">
        <div class="chart-title">报修状态分布</div>
        <div ref="repairChart" class="chart"></div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onBeforeUnmount } from 'vue'
import * as echarts from 'echarts'
import { getOverview, getDeviceUsage, getReservationTrend, getRepairSummary } from '../api/stats'

const overview = ref({})
const deviceChart = ref()
const trendChart = ref()
const repairChart = ref()

let deviceInstance = null
let trendInstance = null
let repairInstance = null

const cards = computed(() => [
  { label: '设备总数', value: overview.value.deviceCount ?? 0, icon: '📦', bg: '#eef2ff' },
  { label: '用户总数', value: overview.value.userCount ?? 0, icon: '👥', bg: '#ecfdf5' },
  { label: '预约总数', value: overview.value.reservationCount ?? 0, icon: '📅', bg: '#e0f2fe' },
  { label: '待审核预约', value: overview.value.pendingReservation ?? 0, icon: '⏳', bg: '#fff7ed' },
  { label: '待处理报修', value: overview.value.pendingRepair ?? 0, icon: '🔧', bg: '#fef2f2' },
  { label: '使用记录', value: overview.value.usageCount ?? 0, icon: '✅', bg: '#f5f3ff' }
])

async function load() {
  const [ov, deviceUsage, trend, repair] = await Promise.all([
    getOverview(),
    getDeviceUsage(),
    getReservationTrend(),
    getRepairSummary()
  ])
  overview.value = ov
  renderDeviceChart(deviceUsage)
  renderTrendChart(trend)
  renderRepairChart(repair)
}

function renderDeviceChart(data) {
  deviceInstance = echarts.init(deviceChart.value)
  deviceInstance.setOption({
    tooltip: { trigger: 'axis' },
    grid: { left: 44, right: 20, top: 20, bottom: 30 },
    xAxis: {
      type: 'category',
      data: data.map((i) => i.deviceName),
      axisLabel: { interval: 0, fontSize: 11 }
    },
    yAxis: { type: 'value', minInterval: 1 },
    series: [
      {
        type: 'bar',
        data: data.map((i) => i.count),
        barWidth: 26,
        itemStyle: { color: '#4f6ef7', borderRadius: [6, 6, 0, 0] }
      }
    ]
  })
}

function renderTrendChart(data) {
  trendInstance = echarts.init(trendChart.value)
  trendInstance.setOption({
    tooltip: { trigger: 'axis' },
    grid: { left: 36, right: 20, top: 20, bottom: 30 },
    xAxis: { type: 'category', data: data.map((i) => i.day), boundaryGap: false },
    yAxis: { type: 'value', minInterval: 1 },
    series: [
      {
        type: 'line',
        smooth: true,
        data: data.map((i) => i.count),
        itemStyle: { color: '#8b5cf6' },
        lineStyle: { color: '#8b5cf6', width: 3 },
        areaStyle: { color: 'rgba(139, 92, 246, 0.12)' }
      }
    ]
  })
}

function renderRepairChart(data) {
  repairInstance = echarts.init(repairChart.value)
  const names = { 0: '待处理', 1: '维修中', 2: '已完成', 3: '已驳回' }
  const colors = ['#f59e0b', '#3b82f6', '#22c55e', '#9ca3af']
  repairInstance.setOption({
    tooltip: { trigger: 'item' },
    legend: { bottom: 0 },
    color: colors,
    series: [
      {
        type: 'pie',
        radius: ['42%', '68%'],
        center: ['50%', '45%'],
        data: data.map((i) => ({ name: names[i.status] || '未知', value: i.count })),
        label: { formatter: '{b}\n{c} 单' },
        itemStyle: { borderRadius: 6, borderColor: '#fff', borderWidth: 2 }
      }
    ]
  })
}

function resize() {
  deviceInstance?.resize()
  trendInstance?.resize()
  repairInstance?.resize()
}

onMounted(() => {
  load()
  window.addEventListener('resize', resize)
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', resize)
  deviceInstance?.dispose()
  trendInstance?.dispose()
  repairInstance?.dispose()
})
</script>

<style scoped>
.page {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.stat-grid {
  display: grid;
  grid-template-columns: repeat(6, 1fr);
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
  width: 44px;
  height: 44px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 20px;
  border-radius: 12px;
}

.stat-value {
  font-size: 24px;
  font-weight: 700;
  color: #1f2937;
  line-height: 1;
}

.stat-label {
  margin-top: 6px;
  font-size: 12px;
  color: #8a94a6;
}

.chart-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 20px;
}

.chart-card {
  padding: 20px;
}

.chart-card:last-child {
  grid-column: span 2;
}

.chart-title {
  font-size: 15px;
  font-weight: 700;
  color: #1f2937;
  margin-bottom: 12px;
}

.chart {
  height: 300px;
}

@media (max-width: 1400px) {
  .stat-grid {
    grid-template-columns: repeat(3, 1fr);
  }
}
</style>

