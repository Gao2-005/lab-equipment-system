<template>
  <div class="page">
    <div class="stat-grid">
      <div class="stat-card">
        <div class="stat-icon total">📦</div>
        <div class="stat-body">
          <div class="stat-value">{{ overview.total }}</div>
          <div class="stat-label">设备总数</div>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon available">✅</div>
        <div class="stat-body">
          <div class="stat-value">{{ overview.available }}</div>
          <div class="stat-label">可用设备</div>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon repairing">🔧</div>
        <div class="stat-body">
          <div class="stat-value">{{ overview.repairing }}</div>
          <div class="stat-label">维修中</div>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon scrapped">🗑️</div>
        <div class="stat-body">
          <div class="stat-value">{{ overview.scrapped }}</div>
          <div class="stat-label">已报废</div>
        </div>
      </div>
    </div>

    <div class="toolbar surface-card">
      <div class="toolbar-left">
        <el-input
          v-model="query.keyword"
          placeholder="搜索设备名称 / 编号"
          clearable
          class="search-input"
          @keyup.enter="search"
        >
          <template #prefix><el-icon><Search /></el-icon></template>
        </el-input>
        <el-select v-model="query.categoryId" placeholder="设备分类" clearable class="filter-select">
          <el-option v-for="c in categories" :key="c.id" :label="c.name" :value="c.id" />
        </el-select>
        <el-select v-model="query.labId" placeholder="所属实验室" clearable class="filter-select">
          <el-option v-for="l in labs" :key="l.id" :label="l.name" :value="l.id" />
        </el-select>
        <el-select v-model="query.status" placeholder="设备状态" clearable class="filter-select">
          <el-option label="可用" :value="0" />
          <el-option label="维修中" :value="1" />
          <el-option label="报废" :value="2" />
        </el-select>
      </div>
      <div class="toolbar-right">
        <el-button v-if="isAdmin" type="primary" @click="openCreate">新增设备</el-button>
        <el-button type="primary" plain @click="search">查询</el-button>
        <el-button @click="reset">重置</el-button>
      </div>
    </div>

    <div class="device-grid" v-loading="loading">
      <div v-for="d in records" :key="d.id" class="device-card">
        <div class="card-head" :class="statusClass(d.status)">
          <div class="device-icon">{{ iconFor(d.categoryName) }}</div>
          <el-tag :type="tagType(d.status)" effect="light" round size="small">{{ d.statusText }}</el-tag>
        </div>
        <div class="device-name" :title="d.name">{{ d.name }}</div>
        <div class="device-no">{{ d.deviceNo }}</div>
        <div class="device-info">
          <div class="info-row"><span>分类</span><b>{{ d.categoryName || '—' }}</b></div>
          <div class="info-row"><span>实验室</span><b>{{ d.labName || '—' }}</b></div>
          <div class="info-row"><span>型号</span><b>{{ d.model || '—' }}</b></div>
          <div class="info-row"><span>位置</span><b>{{ d.location || '—' }}</b></div>
        </div>
        <div class="card-foot">
          <span class="foot-date">{{ d.purchaseDate || '未知购置日期' }}</span>
          <div class="foot-actions">
            <template v-if="isAdmin">
              <el-button size="small" type="primary" link @click="openEdit(d)">编辑</el-button>
              <el-button size="small" type="danger" link @click="remove(d)">删除</el-button>
            </template>
            <el-button v-else size="small" type="primary" link @click="openReserve(d)">预约使用</el-button>
          </div>
        </div>
      </div>
    </div>

    <el-empty v-if="!loading && records.length === 0" description="没有找到符合条件的设备" />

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

    <el-dialog v-model="dialogVisible" :title="editingId ? '编辑设备' : '新增设备'" width="680px" destroy-on-close>
      <el-form :model="form" :rules="formRules" ref="formRef" label-width="88px">
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="设备编号" prop="deviceNo">
              <el-input v-model="form.deviceNo" placeholder="如 PC-A301-001" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="设备名称" prop="name">
              <el-input v-model="form.name" placeholder="设备名称" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="分类" prop="categoryId">
              <el-select v-model="form.categoryId" placeholder="选择分类" style="width: 100%">
                <el-option v-for="c in categories" :key="c.id" :label="c.name" :value="c.id" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="实验室" prop="labId">
              <el-select v-model="form.labId" placeholder="选择实验室" style="width: 100%">
                <el-option v-for="l in labs" :key="l.id" :label="l.name" :value="l.id" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="型号">
              <el-input v-model="form.model" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="厂商">
              <el-input v-model="form.manufacturer" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="规格参数">
              <el-input v-model="form.spec" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="存放位置">
              <el-input v-model="form.location" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="购置日期">
              <el-date-picker v-model="form.purchaseDate" type="date" value-format="YYYY-MM-DD" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="单价">
              <el-input-number v-model="form.price" :min="0" :precision="2" :controls="false" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="状态">
              <el-select v-model="form.status" style="width: 100%">
                <el-option label="可用" :value="0" />
                <el-option label="维修中" :value="1" />
                <el-option label="报废" :value="2" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="描述">
              <el-input v-model="form.description" type="textarea" :rows="2" />
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="save">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="reserveVisible" title="预约设备" width="520px" destroy-on-close>
      <div class="reserve-device">
        <span class="reserve-device-label">预约设备</span>
        <b>{{ reserveTarget?.name }}</b>
        <span class="reserve-device-no">{{ reserveTarget?.deviceNo }}</span>
      </div>
      <el-form :model="reserveForm" :rules="reserveRules" ref="reserveFormRef" label-width="88px">
        <el-form-item label="使用日期" prop="date">
          <el-date-picker
            v-model="reserveForm.date"
            type="date"
            value-format="YYYY-MM-DD"
            :disabled-date="disabledDate"
            placeholder="选择日期"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="开始时间" prop="startTime">
          <el-time-select
            v-model="reserveForm.startTime"
            start="08:00"
            step="00:30"
            end="22:00"
            placeholder="开始时间"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="结束时间" prop="endTime">
          <el-time-select
            v-model="reserveForm.endTime"
            start="08:00"
            step="00:30"
            end="22:00"
            :min-time="reserveForm.startTime"
            placeholder="结束时间"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="使用用途" prop="purpose">
          <el-input v-model="reserveForm.purpose" type="textarea" :rows="3" placeholder="请说明实验或使用内容" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="reserveVisible = false">取消</el-button>
        <el-button type="primary" :loading="reserving" @click="submitReserve">提交预约</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  listDevices,
  getLabs,
  getCategories,
  getDeviceOverview,
  createDevice,
  updateDevice,
  deleteDevice
} from '../api/device'
import { useAuthStore } from '../stores/auth'
import { createReservation } from '../api/reservation'

const auth = useAuthStore()
const isAdmin = computed(() => auth.user?.role === 1)

const loading = ref(false)
const records = ref([])
const total = ref(0)
const labs = ref([])
const categories = ref([])
const overview = ref({ total: 0, available: 0, repairing: 0, scrapped: 0 })
const dialogVisible = ref(false)
const saving = ref(false)
const editingId = ref(null)
const formRef = ref()
const reserveVisible = ref(false)
const reserving = ref(false)
const reserveTarget = ref(null)
const reserveFormRef = ref()

const reserveForm = reactive({
  date: '',
  startTime: '',
  endTime: '',
  purpose: ''
})

const reserveRules = {
  date: [{ required: true, message: '请选择日期', trigger: 'change' }],
  startTime: [{ required: true, message: '请选择开始时间', trigger: 'change' }],
  endTime: [{ required: true, message: '请选择结束时间', trigger: 'change' }],
  purpose: [{ required: true, message: '请填写使用用途', trigger: 'blur' }]
}

const emptyForm = () => ({
  deviceNo: '',
  name: '',
  categoryId: null,
  labId: null,
  model: '',
  spec: '',
  manufacturer: '',
  purchaseDate: null,
  price: null,
  location: '',
  status: 0,
  description: ''
})

const form = reactive(emptyForm())

const formRules = {
  deviceNo: [{ required: true, message: '请输入设备编号', trigger: 'blur' }],
  name: [{ required: true, message: '请输入设备名称', trigger: 'blur' }],
  categoryId: [{ required: true, message: '请选择分类', trigger: 'change' }],
  labId: [{ required: true, message: '请选择实验室', trigger: 'change' }]
}

const query = reactive({
  keyword: '',
  categoryId: null,
  labId: null,
  status: null,
  pageNum: 1,
  pageSize: 9
})

async function load() {
  loading.value = true
  try {
    const data = await listDevices(query)
    records.value = data.records
    total.value = data.total
  } finally {
    loading.value = false
  }
}

async function loadMeta() {
  const [labList, categoryList, stat] = await Promise.all([
    getLabs(),
    getCategories(),
    getDeviceOverview()
  ])
  labs.value = labList
  categories.value = categoryList
  overview.value = stat
}

function search() {
  query.pageNum = 1
  load()
}

function reset() {
  query.keyword = ''
  query.categoryId = null
  query.labId = null
  query.status = null
  query.pageNum = 1
  load()
}

function onPageChange(page) {
  query.pageNum = page
  load()
}

function openCreate() {
  editingId.value = null
  Object.assign(form, emptyForm())
  dialogVisible.value = true
}

function openEdit(device) {
  editingId.value = device.id
  Object.assign(form, {
    deviceNo: device.deviceNo,
    name: device.name,
    categoryId: device.categoryId,
    labId: device.labId,
    model: device.model,
    spec: device.spec,
    manufacturer: device.manufacturer,
    purchaseDate: device.purchaseDate,
    price: device.price,
    location: device.location,
    status: device.status,
    description: device.description
  })
  dialogVisible.value = true
}

async function save() {
  await formRef.value.validate()
  saving.value = true
  try {
    if (editingId.value) {
      await updateDevice(editingId.value, { ...form })
      ElMessage.success('设备已更新')
    } else {
      await createDevice({ ...form })
      ElMessage.success('设备已添加')
    }
    dialogVisible.value = false
    load()
    loadMeta()
  } finally {
    saving.value = false
  }
}

async function remove(device) {
  await ElMessageBox.confirm(`确定删除设备「${device.name}」吗？此操作不可恢复。`, '删除确认', {
    type: 'warning',
    confirmButtonText: '删除',
    cancelButtonText: '取消'
  })
  await deleteDevice(device.id)
  ElMessage.success('设备已删除')
  load()
  loadMeta()
}

function disabledDate(date) {
  const today = new Date()
  today.setHours(0, 0, 0, 0)
  return date.getTime() < today.getTime()
}

function openReserve(device) {
  reserveTarget.value = device
  Object.assign(reserveForm, { date: '', startTime: '', endTime: '', purpose: '' })
  reserveVisible.value = true
}

async function submitReserve() {
  await reserveFormRef.value.validate()
  if (reserveForm.startTime >= reserveForm.endTime) {
    ElMessage.warning('结束时间必须晚于开始时间')
    return
  }
  reserving.value = true
  try {
    await createReservation({
      deviceId: reserveTarget.value.id,
      startTime: `${reserveForm.date} ${reserveForm.startTime}`,
      endTime: `${reserveForm.date} ${reserveForm.endTime}`,
      purpose: reserveForm.purpose
    })
    ElMessage.success('预约已提交，等待管理员审批')
    reserveVisible.value = false
  } finally {
    reserving.value = false
  }
}

function tagType(status) {
  return status === 0 ? 'success' : status === 1 ? 'warning' : 'info'
}

function statusClass(status) {
  return status === 0 ? 'is-available' : status === 1 ? 'is-repairing' : 'is-scrapped'
}

function iconFor(categoryName) {
  const map = {
    计算机类: '💻',
    测量仪器: '📟',
    光学仪器: '🔬',
    机械类: '⚙️',
    其他: '📦'
  }
  return map[categoryName] || '📦'
}

onMounted(() => {
  loadMeta()
  load()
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
  grid-template-columns: repeat(4, 1fr);
  gap: 18px;
}

.stat-card {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 22px;
  background: #fff;
  border-radius: 14px;
  box-shadow: 0 1px 3px rgba(17, 24, 39, 0.06);
}

.stat-icon {
  width: 52px;
  height: 52px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
  border-radius: 14px;
}

.stat-icon.total {
  background: #eef2ff;
}

.stat-icon.available {
  background: #ecfdf5;
}

.stat-icon.repairing {
  background: #fff7ed;
}

.stat-icon.scrapped {
  background: #f3f4f6;
}

.stat-value {
  font-size: 28px;
  font-weight: 700;
  color: #1f2937;
  line-height: 1;
}

.stat-label {
  margin-top: 7px;
  font-size: 13px;
  color: #8a94a6;
}

.toolbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  padding: 18px 20px;
}

.toolbar-left {
  display: flex;
  align-items: center;
  gap: 12px;
  flex-wrap: wrap;
}

.search-input {
  width: 240px;
}

.filter-select {
  width: 150px;
}

.device-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 18px;
  min-height: 120px;
}

.device-card {
  background: #fff;
  border-radius: 14px;
  padding: 18px;
  box-shadow: 0 1px 3px rgba(17, 24, 39, 0.06);
  transition: transform 0.2s, box-shadow 0.2s;
}

.device-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 14px 28px rgba(31, 41, 55, 0.12);
}

.card-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 14px;
}

.device-icon {
  width: 44px;
  height: 44px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 22px;
  border-radius: 12px;
}

.is-available .device-icon {
  background: #ecfdf5;
}

.is-repairing .device-icon {
  background: #fff7ed;
}

.is-scrapped .device-icon {
  background: #f3f4f6;
}

.device-name {
  font-size: 16px;
  font-weight: 700;
  color: #1f2937;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.device-no {
  margin: 4px 0 16px;
  font-size: 12px;
  color: #9aa3b2;
  font-family: 'SFMono-Regular', Consolas, monospace;
}

.device-info {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 10px 16px;
  padding: 14px 0;
  border-top: 1px solid #f1f3f8;
  border-bottom: 1px solid #f1f3f8;
}

.info-row {
  display: flex;
  flex-direction: column;
  gap: 3px;
  min-width: 0;
}

.info-row span {
  font-size: 12px;
  color: #9aa3b2;
}

.info-row b {
  font-size: 13px;
  font-weight: 600;
  color: #374151;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.card-foot {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding-top: 14px;
}

.foot-date {
  font-size: 12px;
  color: #9aa3b2;
}

.foot-actions {
  display: flex;
  align-items: center;
  gap: 4px;
}

.reserve-device {
  display: flex;
  align-items: baseline;
  gap: 8px;
  margin-bottom: 18px;
  padding: 12px 14px;
  background: #f7f8fc;
  border-radius: 10px;
}

.reserve-device-label {
  font-size: 12px;
  color: #8a94a6;
}

.reserve-device-no {
  font-size: 12px;
  color: #9aa3b2;
  font-family: 'SFMono-Regular', Consolas, monospace;
}

.pager-wrap {
  display: flex;
  justify-content: flex-end;
}

@media (max-width: 1200px) {
  .stat-grid {
    grid-template-columns: repeat(2, 1fr);
  }
  .device-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}
</style>

