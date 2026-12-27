<template>
  <div class="page">
    <div class="surface-card list-card">
      <el-tabs v-model="activeStatus" @tab-change="onTabChange">
        <el-tab-pane label="待处理" name="0" />
        <el-tab-pane label="维修中" name="1" />
        <el-tab-pane label="已完成" name="2" />
        <el-tab-pane label="全部" name="all" />
      </el-tabs>

      <el-table :data="records" v-loading="loading">
        <el-table-column prop="repairNo" label="报修单号" width="170" />
        <el-table-column label="设备" min-width="150">
          <template #default="{ row }">
            <div class="cell-main">{{ row.deviceName }}</div>
            <div class="cell-sub">{{ row.deviceNo }}</div>
          </template>
        </el-table-column>
        <el-table-column prop="applicantName" label="报修人" width="100" />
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
        <el-table-column label="操作" width="170" fixed="right">
          <template #default="{ row }">
            <el-button v-if="row.status === 0" size="small" type="primary" link @click="handle(row, 'accept')">受理</el-button>
            <el-button v-if="row.status === 0" size="small" type="danger" link @click="handle(row, 'reject')">驳回</el-button>
            <el-button v-if="row.status === 1" size="small" type="success" link @click="handle(row, 'finish')">完成</el-button>
            <span v-if="row.status === 2 || row.status === 3" class="cell-sub">—</span>
          </template>
        </el-table-column>
      </el-table>

      <div class="pager-wrap">
        <el-pagination background layout="total, prev, pager, next" :total="total" :page-size="query.pageSize" :current-page="query.pageNum" @current-change="onPageChange" />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { allRepairs, acceptRepair, finishRepair, rejectRepair } from '../api/repair'

const loading = ref(false)
const records = ref([])
const total = ref(0)
const activeStatus = ref('0')

const query = reactive({ status: 0, pageNum: 1, pageSize: 10 })

async function load() {
  loading.value = true
  try {
    const data = await allRepairs(query)
    records.value = data.records
    total.value = data.total
  } finally {
    loading.value = false
  }
}

function onTabChange(name) {
  activeStatus.value = name
  query.status = name === 'all' ? null : Number(name)
  query.pageNum = 1
  load()
}

function onPageChange(page) {
  query.pageNum = page
  load()
}

async function handle(row, action) {
  const isReject = action === 'reject'
  const { value } = await ElMessageBox.prompt(
    isReject ? '请填写驳回原因' : '可填写处理备注（可留空）',
    action === 'accept' ? '受理报修' : action === 'finish' ? '完成维修' : '驳回报修',
    {
      inputPlaceholder: '备注',
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      inputValidator: isReject ? (v) => (v && v.trim() ? true : '请填写驳回原因') : undefined
    }
  )
  if (action === 'accept') {
    await acceptRepair(row.id, value || '')
    ElMessage.success('已受理，设备已标记为维修中')
  } else if (action === 'finish') {
    await finishRepair(row.id, value || '')
    ElMessage.success('维修完成，设备已恢复可用')
  } else {
    await rejectRepair(row.id, value)
    ElMessage.success('已驳回')
  }
  load()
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

onMounted(load)
</script>

<style scoped>
.page {
  display: flex;
  flex-direction: column;
}

.list-card {
  padding: 8px 20px 20px;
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
</style>

