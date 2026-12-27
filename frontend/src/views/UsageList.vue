<template>
  <div class="page">
    <div class="surface-card list-card">
      <el-tabs v-model="tab" @tab-change="onTabChange">
        <el-tab-pane label="待登记" name="pending" />
        <el-tab-pane label="使用记录" name="records" />
      </el-tabs>

      <template v-if="tab === 'pending'">
        <div class="toolbar-row">
          <el-button type="danger" plain :disabled="selected.length === 0" @click="batchNoshow">批量登记失约</el-button>
          <span class="hint">预约时段已结束且尚未登记的预约会出现在这里</span>
        </div>
        <el-table :data="pending" v-loading="loading" @selection-change="onSelect">
          <el-table-column type="selection" width="50" />
          <el-table-column label="设备" min-width="150">
            <template #default="{ row }">
              <div class="cell-main">{{ row.deviceName }}</div>
              <div class="cell-sub">{{ row.deviceNo }}</div>
            </template>
          </el-table-column>
          <el-table-column label="使用时间" min-width="180">
            <template #default="{ row }">{{ fmtTime(row.startTime) }} ~ {{ fmtTime(row.endTime) }}</template>
          </el-table-column>
          <el-table-column prop="userName" label="预约人" width="100" />
          <el-table-column prop="purpose" label="用途" min-width="150" show-overflow-tooltip />
          <el-table-column label="操作" width="90" fixed="right">
            <template #default="{ row }">
              <el-button size="small" type="primary" link @click="openRegister(row)">登记</el-button>
            </template>
          </el-table-column>
        </el-table>
        <el-empty v-if="!loading && pending.length === 0" description="暂无待登记的预约" />
      </template>

      <template v-else>
        <el-table :data="records" v-loading="loading">
          <el-table-column prop="reservationId" label="预约ID" width="90" />
          <el-table-column prop="deviceId" label="设备ID" width="90" />
          <el-table-column label="使用状态" width="110">
            <template #default="{ row }">
              <el-tag :type="useStatusType(row.useStatus)" effect="light">{{ useStatusText(row.useStatus) }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="remark" label="备注" min-width="180" show-overflow-tooltip />
          <el-table-column label="登记时间" width="170">
            <template #default="{ row }">{{ fmtTime(row.checkTime) }}</template>
          </el-table-column>
        </el-table>
        <div class="pager-wrap">
          <el-pagination background layout="total, prev, pager, next" :total="total" :page-size="10" :current-page="pageNum" @current-change="onPageChange" />
        </div>
      </template>
    </div>

    <el-dialog v-model="registerVisible" title="登记使用" width="440px" destroy-on-close>
      <el-form label-width="90px">
        <el-form-item label="使用状态">
          <el-radio-group v-model="registerForm.useStatus">
            <el-radio :label="1">正常使用</el-radio>
            <el-radio :label="2">提前结束</el-radio>
            <el-radio :label="3">失约</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="registerForm.remark" type="textarea" :rows="3" placeholder="登记备注（可选）" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="registerVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="submitRegister">提交登记</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { pendingUsages, registerUsage, batchNoshow as batchNoshowApi, listUsages } from '../api/usage'

const tab = ref('pending')
const loading = ref(false)
const pending = ref([])
const records = ref([])
const total = ref(0)
const pageNum = ref(1)
const selected = ref([])
const registerVisible = ref(false)
const saving = ref(false)
const registerTarget = ref(null)

const registerForm = reactive({
  useStatus: 1,
  remark: ''
})

async function loadPending() {
  loading.value = true
  try {
    pending.value = await pendingUsages()
  } finally {
    loading.value = false
  }
}

async function loadRecords() {
  loading.value = true
  try {
    const data = await listUsages({ pageNum: pageNum.value, pageSize: 10 })
    records.value = data.records
    total.value = data.total
  } finally {
    loading.value = false
  }
}

function onTabChange() {
  if (tab.value === 'pending') {
    loadPending()
  } else {
    loadRecords()
  }
}

function onPageChange(page) {
  pageNum.value = page
  loadRecords()
}

function onSelect(rows) {
  selected.value = rows
}

function openRegister(row) {
  registerTarget.value = row
  registerForm.useStatus = 1
  registerForm.remark = ''
  registerVisible.value = true
}

async function submitRegister() {
  saving.value = true
  try {
    await registerUsage({ reservationId: registerTarget.value.id, ...registerForm })
    ElMessage.success('登记成功')
    registerVisible.value = false
    loadPending()
  } finally {
    saving.value = false
  }
}

async function batchNoshow() {
  const ids = selected.value.map((r) => r.id)
  await ElMessageBox.confirm(`将 ${ids.length} 条预约批量登记为失约，是否继续？`, '批量失约', {
    type: 'warning',
    confirmButtonText: '确定',
    cancelButtonText: '取消'
  })
  await batchNoshowApi(ids)
  ElMessage.success('已批量登记失约')
  loadPending()
}

function useStatusText(status) {
  return status === 1 ? '正常使用' : status === 2 ? '提前结束' : '失约'
}

function useStatusType(status) {
  return status === 1 ? 'success' : status === 2 ? 'warning' : 'danger'
}

function fmtTime(time) {
  if (!time) return '—'
  return time.replace('T', ' ').slice(0, 16)
}

onMounted(loadPending)
</script>

<style scoped>
.page {
  display: flex;
  flex-direction: column;
}

.list-card {
  padding: 8px 20px 20px;
}

.toolbar-row {
  display: flex;
  align-items: center;
  gap: 14px;
  margin-bottom: 16px;
}

.hint {
  font-size: 13px;
  color: #9aa3b2;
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

