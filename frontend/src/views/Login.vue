<template>
  <div class="login-page">
    <div class="hero">
      <div class="hero-content">
        <div class="hero-badge">🔬</div>
        <h1>实验室设备预约<br />与使用管理系统</h1>
        <p class="hero-sub">分时段预约 · 冲突自动检测 · 全程可追溯</p>
        <div class="hero-features">
          <div class="feature"><span class="feature-dot"></span>设备台账管理</div>
          <div class="feature"><span class="feature-dot"></span>预约审批核销</div>
          <div class="feature"><span class="feature-dot"></span>报修状态追踪</div>
          <div class="feature"><span class="feature-dot"></span>三级权限体系</div>
        </div>
      </div>
      <div class="circle circle-a"></div>
      <div class="circle circle-b"></div>
      <div class="circle circle-c"></div>
    </div>

    <div class="panel">
      <div class="panel-inner">
        <div class="panel-head">
          <h2>欢迎回来</h2>
          <p>登录后开始管理你的实验室</p>
        </div>
        <el-form :model="form" :rules="rules" ref="formRef" label-width="0" @keyup.enter="submit">
          <el-form-item prop="username">
            <el-input v-model="form.username" placeholder="请输入账号" size="large" class="field">
              <template #prefix><el-icon><User /></el-icon></template>
            </el-input>
          </el-form-item>
          <el-form-item prop="password">
            <el-input v-model="form.password" type="password" placeholder="请输入密码" size="large" show-password class="field">
              <template #prefix><el-icon><Lock /></el-icon></template>
            </el-input>
          </el-form-item>
          <el-button type="primary" size="large" class="login-btn" :loading="loading" @click="submit">
            登 录
          </el-button>
        </el-form>
        <div class="demo">
          <div class="demo-title">演示账号（点击快速填充）</div>
          <div class="demo-row" @click="fill('admin', 'admin123')">
            <span class="demo-role admin">管理员</span> admin / admin123
          </div>
          <div class="demo-row" @click="fill('teacher', '123456')">
            <span class="demo-role teacher">教师</span> teacher / 123456
          </div>
          <div class="demo-row" @click="fill('student', '123456')">
            <span class="demo-role student">学生</span> student / 123456
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useAuthStore } from '../stores/auth'

const router = useRouter()
const auth = useAuthStore()
const formRef = ref()
const loading = ref(false)

const form = reactive({
  username: 'student',
  password: '123456'
})

const rules = {
  username: [{ required: true, message: '请输入账号', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

function fill(username, password) {
  form.username = username
  form.password = password
}

async function submit() {
  await formRef.value.validate()
  loading.value = true
  try {
    await auth.login(form)
    ElMessage.success('登录成功')
    router.push('/')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-page {
  min-height: 100vh;
  display: flex;
  background: #fff;
}

.hero {
  position: relative;
  flex: 0 0 54%;
  display: flex;
  align-items: center;
  padding: 0 72px;
  overflow: hidden;
  background: linear-gradient(140deg, #4f6ef7 0%, #6d5df0 55%, #8b5cf6 100%);
  color: #fff;
}

.hero-content {
  position: relative;
  z-index: 2;
}

.hero-badge {
  width: 64px;
  height: 64px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 32px;
  background: rgba(255, 255, 255, 0.16);
  border: 1px solid rgba(255, 255, 255, 0.24);
  border-radius: 18px;
  margin-bottom: 34px;
  backdrop-filter: blur(6px);
}

.hero h1 {
  margin: 0;
  font-size: 40px;
  line-height: 1.3;
  font-weight: 700;
  letter-spacing: 0.5px;
}

.hero-sub {
  margin: 20px 0 34px;
  font-size: 16px;
  color: rgba(255, 255, 255, 0.82);
}

.hero-features {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 16px 32px;
}

.feature {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 14px;
  color: rgba(255, 255, 255, 0.9);
}

.feature-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: #7ef0c3;
  box-shadow: 0 0 0 4px rgba(126, 240, 195, 0.18);
}

.circle {
  position: absolute;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.08);
}

.circle-a {
  width: 360px;
  height: 360px;
  right: -120px;
  top: -120px;
}

.circle-b {
  width: 260px;
  height: 260px;
  right: 80px;
  bottom: -100px;
  background: rgba(255, 255, 255, 0.06);
}

.circle-c {
  width: 120px;
  height: 120px;
  left: 40%;
  bottom: 12%;
  background: rgba(255, 255, 255, 0.1);
}

.panel {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 40px;
}

.panel-inner {
  width: 360px;
}

.panel-head h2 {
  margin: 0;
  font-size: 28px;
  color: #1f2937;
}

.panel-head p {
  margin: 10px 0 32px;
  color: #8a94a6;
  font-size: 14px;
}

.field :deep(.el-input__wrapper) {
  border-radius: 10px;
  padding: 4px 14px;
}

.login-btn {
  width: 100%;
  height: 46px;
  font-size: 16px;
  border-radius: 10px;
  letter-spacing: 4px;
  background: linear-gradient(135deg, #4f6ef7, #8b5cf6);
  border: none;
}

.demo {
  margin-top: 30px;
  padding: 18px;
  border-radius: 12px;
  background: #f7f8fc;
}

.demo-title {
  margin-bottom: 12px;
  font-size: 12px;
  color: #8a94a6;
}

.demo-row {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 6px 0;
  font-size: 13px;
  color: #4b5563;
  cursor: pointer;
}

.demo-row:hover {
  color: #4f6ef7;
}

.demo-role {
  display: inline-block;
  min-width: 44px;
  text-align: center;
  padding: 2px 8px;
  border-radius: 999px;
  font-size: 12px;
}

.demo-role.admin {
  background: #ede9fe;
  color: #7c3aed;
}

.demo-role.teacher {
  background: #dbeafe;
  color: #2563eb;
}

.demo-role.student {
  background: #d1fae5;
  color: #059669;
}

@media (max-width: 900px) {
  .hero {
    display: none;
  }
}
</style>

