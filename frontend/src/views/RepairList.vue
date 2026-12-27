<template>
  <div class="page">
    <div class="surface-card list-card">
      <div class="toolbar-row">
        <el-button type="primary" @click="openCreate">提交报修</el-button>
      </div>

      <el-table :data="records" v-loading="loading">
        <el-table-column prop="repairNo" label="报修单号" width="170" />
        <el-table-column label="设备" min-width="150">
          <template #default="{ row }">
            <div class="cell-main">{{ row.deviceName }}</div>
            <div class="cell-sub">{{ row.deviceNo }}</div>
          </template>
        </el-table-column>
        <el-table-column prop="faultType" label="故障类型" width="110">
          <template #default="{ row }">{{ row.faultType || '—' }}</template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="statusType(row.status)" effect="light">{{ row.statusText }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="报修时间" width="170">
          <template #default="{ row }">{{ fmtTime(row.applyTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="90" fixed="right">
          <template #default="{ row }">
            <el-button size="small" type="primary" link @click="openDetail(row)">详情</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pager-wrap">
        <el-pagination background layout="total, prev, pager, next" :total="total" :page-size="query.pageSize" :current-page="query.pageNum" @current-change="onPageChange" />
      </div>
    </div>

    <el-dialog v-model="createVisible" title="提交报修" width="520px" destroy-on-close>
      <el-form :model="form" :rules="rules" ref="formRef" label-width="88px">
        <el-form-item label="报修设备" prop="deviceId">
          <el-select v-model="form.deviceId" placeholder="选择设备" filterable style="width: 100%">
            <el-option v-for="d in devices" :key="d.id" :label="`${d.name}（${d.deviceNo}）`" :value="d.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="故障类型">
          <el-select v-model="form.faultType" placeholder="选择故障类型" clearable style="width: 100%">
            <el-option label="硬件故障" value="硬件故障" />
            <el-option label="软件故障" value="软件故障" />
            <el-option label="设备损坏" value="设备损坏" />
            <el-option label="其他" value="其他" />
          </el-select>
        </el-form-item>
        <el-form-item label="故障描述" prop="faultDesc">
          <el-input v-model="form.faultDesc" type="textarea" :rows="4" placeholder="请描述故障现象" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="createVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="submit">提交</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="detailVisible" title="报修详情" width="520px">
      <div v-if="detail" class="detail">
        <div class="detail-row"><span>报修单号</span><b>{{ detail.repairNo }}</b></div>
        <div class="detail-row"><span>设备</span><b>{{ detail.deviceName }}（{{ detail.deviceNo }}）</b></div>
        <div class="detail-row"><span>故障描述</span><b>{{ detail.faultDesc }}</b></div>
        <div class="detail-row"><span>当前状态</span><b>{{ detail.statusText }}</b></div>
        <el-timeline v-if="detail.processes?.length" style="margin-top: 18px">
          <el-timeline-item v-for="(p, i) in detail.processes" :key="i" :timestamp="fmtTime(p.createTime)">
            {{ p.action }}<span v-if="p.remark">：{{ p.remark }}</span>
          </el-timeline-item>
        </el-timeline>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { myRepairs, createRepair, repairDetail } from '../api/repair'
import { listDevices } from '../api/device'

const loading = ref(false)
const records = ref([])
const total = ref(0)
const devices = ref([])
const createVisible = ref(false)
const detailVisible = ref(false)
const saving = ref(false)
const detail = ref(null)
const formRef = ref()

const query = reactive({ pageNum: 1, pageSize: 10 })
const form = reactive({ deviceId: null, faultType: '', faultDesc: '' })
const rules = {
  deviceId: [{ required: true, message: '请选择设备', trigger: 'change' }],
  faultDesc: [{ required: true, message: '请描述故障情况', trigger: 'blur' }]
}

async function load() {
  loading.value = true
  try {
    const data = await myRepairs(query)
    records.value = data.records
    total.value = data.total
  } finally {
    loading.value = false
  }
}

async function loadDevices() {
  const data = await listDevices({ pageNum: 1, pageSize: 100 })
  devices.value = data.records
}

function onPageChange(page) {
  query.pageNum = page
  load()
}

function openCreate() {
  Object.assign(form, { deviceId: null, faultType: '', faultDesc: '' })
  createVisible.value = true
}

async function submit() {
  await formRef.value.validate()
  saving.value = true
  try {
    await createRepair({ ...form })
    ElMessage.success('报修已提交')
    createVisible.value = false
    load()
  } finally {
    saving.value = false
  }
}

async function openDetail(row) {
  detail.value = await repairDetail(row.id)
  detailVisible.value = true
}

function statusType(status) {
  if (status === 0) return 'warning'
  if (status === 1) return 'primary'
  if (status === 2) return 'success'
  return 'info'
}

function fmtTime(time) {
  if (!time) return '—'
  return time.replace('T', ' ').slice(0, 16)
}

onMounted(() => {
  load()
  loadDevices()
})
</script>

<style scoped>
.page {
  display: flex;
  flex-direction: column;
}

.list-card {
  padding: 20px;
}

.toolbar-row {
  margin-bottom: 16px;
}

.cell-main {
  font-weight: 600;
  color: #1f2937;
}

.cell-sub {
  margin-top: 2px;
  font-size: 12px;
  color: #9aa3b2;
}

.pager-wrap {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}

.detail-row {
  display: flex;
  gap: 12px;
  padding: 9px 0;
  border-bottom: 1px solid #f1f3f8;
}

.detail-row span {
  flex: 0 0 80px;
  color: #9aa3b2;
  font-size: 13px;
}

.detail-row b {
  flex: 1;
  font-weight: 500;
  color: #1f2937;
  font-size: 14px;
}
</style>

