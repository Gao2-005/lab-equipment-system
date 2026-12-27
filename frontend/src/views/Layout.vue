<template>
  <el-container class="layout">
    <el-aside width="232px" class="aside">
      <div class="logo">
        <span class="logo-badge">🔬</span>
        <div class="logo-text">
          <div class="logo-title">实验室管理</div>
          <div class="logo-sub">Equipment System</div>
        </div>
      </div>

      <el-menu :default-active="$route.path" router class="menu">
        <el-menu-item index="/devices">
          <el-icon><Monitor /></el-icon>
          <span>设备管理</span>
        </el-menu-item>
        <el-menu-item v-if="!isAdmin" index="/reservations">
          <el-icon><Calendar /></el-icon>
          <span>我的预约</span>
        </el-menu-item>
        <el-menu-item v-if="isAdmin" index="/approvals">
          <el-icon><Checked /></el-icon>
          <span>预约审批</span>
        </el-menu-item>
        <el-menu-item v-if="isAdmin" index="/usages">
          <el-icon><Finished /></el-icon>
          <span>使用登记</span>
        </el-menu-item>
        <el-menu-item v-if="!isAdmin" index="/repairs">
          <el-icon><Tools /></el-icon>
          <span>我的报修</span>
        </el-menu-item>
        <el-menu-item v-if="isAdmin" index="/repair-manage">
          <el-icon><Tools /></el-icon>
          <span>报修处理</span>
        </el-menu-item>
        <el-menu-item v-if="isAdmin" index="/dashboard">
          <el-icon><DataLine /></el-icon>
          <span>数据看板</span>
        </el-menu-item>
        <el-menu-item v-if="isAdmin" index="/realtime">
          <el-icon><Odometer /></el-icon>
          <span>大数据面板</span>
        </el-menu-item>
      </el-menu>

      <div class="aside-footer">
        <span class="status-dot"></span>
        <span>系统运行中 · v1.0.0</span>
      </div>
    </el-aside>

    <el-container class="right">
      <el-header class="header">
        <div class="header-left">
          <div class="page-title">{{ pageTitle }}</div>
        </div>
        <el-dropdown trigger="click" @command="onCommand">
          <div class="user-chip">
            <el-avatar :size="34" class="avatar">{{ avatarText }}</el-avatar>
            <div class="user-meta">
              <div class="user-name">{{ auth.user?.realName || auth.user?.username }}</div>
              <div class="user-role">{{ roleText }}</div>
            </div>
            <el-icon class="caret"><ArrowDown /></el-icon>
          </div>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item command="logout">
                <el-icon><SwitchButton /></el-icon>退出登录
              </el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </el-header>

      <el-main class="main">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useAuthStore } from '../stores/auth'

const route = useRoute()
const router = useRouter()
const auth = useAuthStore()

const titles = {
  '/devices': '设备管理',
  '/dashboard': '数据看板',
  '/reservations': '我的预约',
  '/approvals': '预约审批',
  '/usages': '使用登记',
  '/repairs': '我的报修',
  '/repair-manage': '报修处理',
  '/dashboard': '数据看板',
  '/realtime': '实时大数据面板'
}

const pageTitle = computed(() => titles[route.path] || '设备管理')
const avatarText = computed(() => (auth.user?.realName || 'U').slice(0, 1))
const isAdmin = computed(() => auth.user?.role === 1)
const roleText = computed(() => {
  const map = { 0: '学生', 1: '实验室管理员', 2: '教师' }
  return map[auth.user?.role] || ''
})

function onCommand(command) {
  if (command === 'logout') {
    auth.logout()
    router.push('/login')
  }
}
</script>

<style scoped>
.layout {
  height: 100vh;
  background: #f4f6fb;
}

.aside {
  display: flex;
  flex-direction: column;
  background: #fff;
  border-right: 1px solid #edf0f5;
}

.logo {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 22px 20px 18px;
}

.logo-badge {
  width: 42px;
  height: 42px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 22px;
  border-radius: 12px;
  background: linear-gradient(135deg, #4f6ef7, #8b5cf6);
}

.logo-title {
  font-size: 16px;
  font-weight: 700;
  color: #1f2937;
}

.logo-sub {
  font-size: 11px;
  color: #9aa3b2;
  letter-spacing: 0.5px;
}

.menu {
  flex: 1;
  border-right: none;
  padding: 0 12px;
}

.menu :deep(.el-menu-item) {
  height: 48px;
  margin-bottom: 6px;
  border-radius: 10px;
  color: #5b6472;
}

.menu :deep(.el-menu-item:hover) {
  background: #f2f4fd;
  color: #4f6ef7;
}

.menu :deep(.el-menu-item.is-active) {
  background: linear-gradient(135deg, #4f6ef7, #6d5df0);
  color: #fff;
  box-shadow: 0 6px 16px rgba(79, 110, 247, 0.28);
}

.menu :deep(.el-menu-item.is-active .el-icon) {
  color: #fff;
}

.soon {
  margin-left: auto;
}

.aside-footer {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 16px 20px;
  font-size: 12px;
  color: #9aa3b2;
  border-top: 1px solid #f1f3f8;
}

.status-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: #22c55e;
  box-shadow: 0 0 0 3px rgba(34, 197, 94, 0.15);
}

.right {
  min-width: 0;
}

.header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 68px;
  padding: 0 28px;
  background: #fff;
  border-bottom: 1px solid #edf0f5;
}

.page-title {
  font-size: 18px;
  font-weight: 700;
  color: #1f2937;
}

.user-chip {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 5px 10px 5px 5px;
  border-radius: 999px;
  cursor: pointer;
  transition: background 0.2s;
}

.user-chip:hover {
  background: #f4f6fb;
}

.avatar {
  background: linear-gradient(135deg, #4f6ef7, #8b5cf6);
  color: #fff;
  font-weight: 600;
}

.user-name {
  font-size: 14px;
  font-weight: 600;
  color: #1f2937;
  line-height: 1.2;
}

.user-role {
  font-size: 12px;
  color: #9aa3b2;
}

.caret {
  color: #9aa3b2;
}

.main {
  padding: 24px 28px;
  overflow-y: auto;
}
</style>

