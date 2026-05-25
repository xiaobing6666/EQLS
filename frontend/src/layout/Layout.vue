<template>
  <el-container style="height: 100vh">
    <el-aside :width="collapsed ? '64px' : '220px'" style="transition: width 0.3s; background:#1a3a5c; overflow:hidden">
      <div class="logo" :class="{collapsed}">
        <el-icon size="22"><DataAnalysis /></el-icon>
        <span v-if="!collapsed">质量评估系统</span>
      </div>
      <el-menu
        :default-active="$route.path"
        router
        background-color="#1a3a5c"
        text-color="#c0cce8"
        active-text-color="#ffffff"
        :collapse="collapsed"
        :collapse-transition="false"
      >
        <el-menu-item v-for="item in menuItems" :key="item.path" :index="item.path">
          <el-icon><component :is="item.icon" /></el-icon>
          <template #title>{{ item.title }}</template>
        </el-menu-item>
      </el-menu>
    </el-aside>

    <el-container>
      <el-header style="background:white;border-bottom:1px solid #eee;display:flex;align-items:center;justify-content:space-between;padding:0 20px">
        <div style="display:flex;align-items:center;gap:12px">
          <el-icon style="cursor:pointer;font-size:20px" @click="collapsed=!collapsed">
            <Fold v-if="!collapsed" /><Expand v-else />
          </el-icon>
          <el-breadcrumb>
            <el-breadcrumb-item>{{ roleLabel }}</el-breadcrumb-item>
            <el-breadcrumb-item>{{ $route.meta.title }}</el-breadcrumb-item>
          </el-breadcrumb>
        </div>
        <div style="display:flex;align-items:center;gap:12px">
          <span style="font-size:14px;color:#666">{{ userStore.realName }}</span>
          <el-tag :type="roleTagType">{{ roleLabel }}</el-tag>
          <el-button size="small" @click="logout">退出</el-button>
        </div>
      </el-header>
      <el-main style="background:#f5f7fa;padding:20px;overflow-y:auto">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { ref, computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const userStore = useUserStore()
const collapsed = ref(false)

const adminMenus = [
  { path: '/admin/dashboard', title: '总览', icon: 'DataLine' },
  { path: '/admin/students', title: '学生管理', icon: 'User' },
  { path: '/admin/teachers', title: '教师管理', icon: 'Avatar' },
  { path: '/admin/courses', title: '课程管理', icon: 'Reading' },
  { path: '/admin/evaluation', title: '综合评估', icon: 'TrendCharts' },
  { path: '/admin/warnings', title: '预警管理', icon: 'Warning' },
  { path: '/admin/improvement', title: '改进建议', icon: 'Opportunity' }
]
const teacherMenus = [
  { path: '/teacher/dashboard', title: '教学总览', icon: 'DataLine' },
  { path: '/teacher/courses', title: '我的课程', icon: 'Reading' },
  { path: '/teacher/grades', title: '成绩管理', icon: 'EditPen' },
  { path: '/teacher/attendance', title: '考勤管理', icon: 'Calendar' },
  { path: '/teacher/evaluation', title: '教学评估', icon: 'TrendCharts' },
  { path: '/teacher/warnings', title: '学生预警', icon: 'Warning' },
  { path: '/teacher/improvement', title: '改进建议', icon: 'Opportunity' }
]
const studentMenus = [
  { path: '/student/dashboard', title: '学习总览', icon: 'DataLine' },
  { path: '/student/courses', title: '选修课程', icon: 'Reading' },
  { path: '/student/grades', title: '我的成绩', icon: 'DocumentChecked' },
  { path: '/student/attendance', title: '考勤记录', icon: 'Calendar' },
  { path: '/student/evaluation', title: '综合评估', icon: 'TrendCharts' },
  { path: '/student/warnings', title: '预警信息', icon: 'Warning' },
  { path: '/student/improvement', title: '改进建议', icon: 'Opportunity' }
]
const supervisorMenus = [
  { path: '/supervisor/dashboard', title: '质量监督总览', icon: 'DataLine' },
  { path: '/supervisor/evaluation', title: '综合评估报告', icon: 'TrendCharts' },
  { path: '/supervisor/warnings', title: '预警管理', icon: 'Warning' },
  { path: '/supervisor/improvement', title: '改进跟踪', icon: 'Opportunity' }
]

const menuMap = { admin: adminMenus, teacher: teacherMenus, student: studentMenus, supervisor: supervisorMenus }
const menuItems = computed(() => menuMap[userStore.role] || [])

const roleLabels = { admin: '系统管理员', teacher: '教师', student: '学生', supervisor: '督导' }
const roleLabel = computed(() => roleLabels[userStore.role] || '')
const roleTagType = computed(() => ({ admin: 'danger', teacher: 'success', student: 'primary', supervisor: 'warning' }[userStore.role]))

function logout() {
  userStore.logout()
  router.push('/login')
}
</script>

<style scoped>
.logo {
  height: 60px;
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 0 20px;
  color: white;
  font-size: 15px;
  font-weight: bold;
  border-bottom: 1px solid rgba(255,255,255,0.1);
  white-space: nowrap;
  overflow: hidden;
}
.logo.collapsed { justify-content: center; padding: 0; }
</style>
