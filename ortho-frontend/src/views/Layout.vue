<template>
  <el-container class="layout">
    <el-aside width="220px" class="aside">
      <div class="logo">
        <el-icon><FirstAidKit /></el-icon>
        <span>骨科康复云随访</span>
      </div>
      <el-menu :default-active="$route.path" router background-color="#1f2d3d" text-color="#c0c4cc" active-text-color="#409eff">
        <el-menu-item v-for="m in menus" :key="m.path" :index="m.path">
          <el-icon><component :is="m.icon" /></el-icon>
          <span>{{ m.title }}</span>
        </el-menu-item>
      </el-menu>
    </el-aside>
    <el-container>
      <el-header class="header">
        <span class="page-title">{{ currentTitle }}</span>
        <span class="right">
          <el-tag size="small" type="info">{{ roleName }}</el-tag>
          <span class="name">{{ realName }}</span>
          <el-button size="small" @click="logout">退出登录</el-button>
        </span>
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

const route = useRoute()
const router = useRouter()
const role = localStorage.getItem('role') || 'patient'
const realName = localStorage.getItem('realName') || ''

const allMenus = [
  { path: '/home', title: '首页', icon: 'HomeFilled', roles: ['patient', 'doctor', 'admin'] },
  { path: '/plans', title: '康复计划', icon: 'Calendar', roles: ['patient', 'doctor'] },
  { path: '/records', title: '打卡记录', icon: 'EditPen', roles: ['patient', 'doctor'] },
  { path: '/messages', title: '留言咨询', icon: 'ChatDotRound', roles: ['patient', 'doctor'] },
  { path: '/patients', title: '患者管理', icon: 'User', roles: ['doctor'] },
  { path: '/dashboard', title: '统计看板', icon: 'DataAnalysis', roles: ['doctor'] },
  { path: '/users', title: '系统管理', icon: 'Setting', roles: ['admin'] },
]
const menus = computed(() => allMenus.filter((m) => m.roles.includes(role)))
const currentTitle = computed(() => (allMenus.find((m) => m.path === route.path) || {}).title || '')
const roleName = { patient: '患者', doctor: '医生', admin: '管理员' }[role] || role

function logout() {
  localStorage.removeItem('token')
  localStorage.removeItem('role')
  localStorage.removeItem('realName')
  localStorage.removeItem('patientId')
  router.push('/login')
}
</script>

<style scoped>
.layout {
  height: 100%;
}
.aside {
  background: #1f2d3d;
}
.logo {
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  color: #fff;
  font-size: 16px;
  font-weight: 600;
  border-bottom: 1px solid #2b3a4d;
}
.aside :deep(.el-menu) {
  border-right: none;
}
.header {
  background: #fff;
  display: flex;
  align-items: center;
  justify-content: space-between;
  box-shadow: 0 1px 4px rgba(0, 21, 41, 0.08);
}
.page-title {
  font-size: 16px;
  font-weight: 600;
  color: #1f2d3d;
}
.right {
  display: flex;
  align-items: center;
  gap: 10px;
}
.name {
  color: #303133;
}
.main {
  padding: 16px;
}
</style>
