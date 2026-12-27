<template>
  <div class="page">
    <div class="surface-card list-card">
      <el-tabs v-model="activeStatus" @tab-change="onTabChange">
        <el-tab-pane label="全部" name="all" />
        <el-tab-pane label="待审核" name="0" />
        <el-tab-pane label="已通过" name="1" />
        <el-tab-pane label="已驳回" name="2" />
        <el-tab-pane label="已取消" name="3" />
      </el-tabs>

      <el-table :data="records" v-loading="loading">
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
        <el-table-column prop="auditRemark" label="审核备注" min-width="140" show-overflow-tooltip>
          <template #default="{ row }">{{ row.auditRemark || '—' }}</template>
        </el-table-column>
        <el-table-column label="操作" width="90" fixed="right">
          <template #default="{ row }">
            <el-button
              v-if="row.status === 0 || row.status === 1"
              size="small"
              type="danger"
              link
              @click="cancel(row)"
            >
              取消
            </el-button>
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
import { myReservations, cancelReservation } from '../api/reservation'

const loading = ref(false)
const records = ref([])
const total = ref(0)
const activeStatus = ref('all')

const query = reactive({
  status: null,
  pageNum: 1,
  pageSize: 10
})

async function load() {
  loading.value = true
  try {
    const data = await myReservations(query)
    records.value = data.records
    total.value = data.total
  } finally {
    loading.value = false
  }
}

function onTabChange(name) {
  query.status = name === 'all' ? null : Number(name)
  query.pageNum = 1
  load()
}

function onPageChange(page) {
  query.pageNum = page
  load()
}

async function cancel(row) {
  const { value } = await ElMessageBox.prompt('请输入取消原因', '取消预约', {
    inputPlaceholder: '如：实验计划有变',
    confirmButtonText: '确认取消',
    cancelButtonText: '返回',
    inputValidator: (v) => (v && v.trim() ? true : '取消原因不能为空')
  })
  await cancelReservation(row.id, value)
  ElMessage.success('预约已取消')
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

