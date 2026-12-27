<template>
  <div class="page">
    <div class="surface-card list-card">
      <el-tabs v-model="activeStatus" @tab-change="onTabChange">
        <el-tab-pane label="待审核" name="0" />
        <el-tab-pane label="全部" name="all" />
      </el-tabs>

      <el-table :data="records" v-loading="loading">
        <el-table-column label="预约人" width="110">
          <template #default="{ row }">
            <span class="cell-main">{{ row.userName }}</span>
          </template>
        </el-table-column>
        <el-table-column label="设备" min-width="160">
          <template #default="{ row }">
            <div class="cell-main">{{ row.deviceName }}</div>
            <div class="cell-sub">{{ row.deviceNo }}</div>
          </template>
        </el-table-column>
        <el-table-column label="使用时间" min-width="180">
          <template #default="{ row }">
            {{ fmtTime(row.startTime) }} ~ {{ fmtTime(row.endTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="purpose" label="用途" min-width="160" show-overflow-tooltip />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="statusType(row.status)" effect="light">{{ row.statusText }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <template v-if="row.status === 0">
              <el-button size="small" type="success" link @click="approve(row)">通过</el-button>
              <el-button size="small" type="danger" link @click="reject(row)">驳回</el-button>
            </template>
            <span v-else class="cell-sub">—</span>
          </template>
        </el-table-column>
      </el-table>

      <div class="pager-wrap">
        <el-pagination
          background
          layout="total, prev, pager, next"
          :total="total"
          :page-size="query.pageSize"
          :current-page="query.pageNum"
          @current-change="onPageChange"
        />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { pendingReservations, allReservations, approveReservation, rejectReservation } from '../api/reservation'

const loading = ref(false)
const records = ref([])
const total = ref(0)
const activeStatus = ref('0')

const query = reactive({
  pageNum: 1,
  pageSize: 10
})

async function load() {
  loading.value = true
  try {
    const fetchFn = activeStatus.value === '0' ? pendingReservations : allReservations
    const data = await fetchFn(query)
    records.value = data.records
    total.value = data.total
  } finally {
    loading.value = false
  }
}

function onTabChange(name) {
  activeStatus.value = name
  query.pageNum = 1
  load()
}

function onPageChange(page) {
  query.pageNum = page
  load()
}

async function approve(row) {
  const { value } = await ElMessageBox.prompt('可填写审批备注（可留空）', '审批通过', {
    inputPlaceholder: '审批备注',
    confirmButtonText: '通过',
    cancelButtonText: '取消'
  })
  await approveReservation(row.id, value || '')
  ElMessage.success('已通过')
  load()
}

async function reject(row) {
  const { value } = await ElMessageBox.prompt('请填写驳回原因', '审批驳回', {
    inputPlaceholder: '驳回原因',
    confirmButtonText: '驳回',
    cancelButtonText: '取消',
    inputValidator: (v) => (v && v.trim() ? true : '请填写驳回原因')
  })
  await rejectReservation(row.id, value)
  ElMessage.success('已驳回')
  load()
}

function statusType(status) {
  if (status === 0) return 'warning'
  if (status === 1) return 'success'
  if (status === 2) return 'danger'
  return 'info'
}

function fmtTime(time) {
  if (!time) return '—'
  return time.replace('T', ' ').slice(5, 16)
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

