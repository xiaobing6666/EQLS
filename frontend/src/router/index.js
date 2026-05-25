import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  { path: '/', redirect: '/login' },
  { path: '/login', component: () => import('@/views/Login.vue') },
  {
    path: '/admin',
    component: () => import('@/layout/Layout.vue'),
    meta: { role: 'admin' },
    children: [
      { path: '', redirect: '/admin/dashboard' },
      { path: 'dashboard', component: () => import('@/views/admin/Dashboard.vue'), meta: { title: '总览' } },
      { path: 'students', component: () => import('@/views/admin/Students.vue'), meta: { title: '学生管理' } },
      { path: 'teachers', component: () => import('@/views/admin/Teachers.vue'), meta: { title: '教师管理' } },
      { path: 'courses', component: () => import('@/views/admin/Courses.vue'), meta: { title: '课程管理' } },
      { path: 'evaluation', component: () => import('@/views/admin/Evaluation.vue'), meta: { title: '综合评估' } },
      { path: 'warnings', component: () => import('@/views/admin/Warnings.vue'), meta: { title: '预警管理' } },
      { path: 'improvement', component: () => import('@/views/admin/Improvement.vue'), meta: { title: '改进建议' } }
    ]
  },
  {
    path: '/teacher',
    component: () => import('@/layout/Layout.vue'),
    meta: { role: 'teacher' },
    children: [
      { path: '', redirect: '/teacher/dashboard' },
      { path: 'dashboard', component: () => import('@/views/teacher/Dashboard.vue'), meta: { title: '教学总览' } },
      { path: 'courses', component: () => import('@/views/teacher/Courses.vue'), meta: { title: '我的课程' } },
      { path: 'grades', component: () => import('@/views/teacher/Grades.vue'), meta: { title: '成绩管理' } },
      { path: 'attendance', component: () => import('@/views/teacher/Attendance.vue'), meta: { title: '考勤管理' } },
      { path: 'evaluation', component: () => import('@/views/teacher/Evaluation.vue'), meta: { title: '教学评估' } },
      { path: 'warnings', component: () => import('@/views/teacher/Warnings.vue'), meta: { title: '学生预警' } },
      { path: 'improvement', component: () => import('@/views/teacher/Improvement.vue'), meta: { title: '改进建议' } }
    ]
  },
  {
    path: '/student',
    component: () => import('@/layout/Layout.vue'),
    meta: { role: 'student' },
    children: [
      { path: '', redirect: '/student/dashboard' },
      { path: 'dashboard', component: () => import('@/views/student/Dashboard.vue'), meta: { title: '学习总览' } },
      { path: 'courses', component: () => import('@/views/student/Courses.vue'), meta: { title: '选修课程' } },
      { path: 'grades', component: () => import('@/views/student/Grades.vue'), meta: { title: '我的成绩' } },
      { path: 'attendance', component: () => import('@/views/student/Attendance.vue'), meta: { title: '考勤记录' } },
      { path: 'evaluation', component: () => import('@/views/student/Evaluation.vue'), meta: { title: '综合评估' } },
      { path: 'warnings', component: () => import('@/views/student/Warnings.vue'), meta: { title: '预警信息' } },
      { path: 'improvement', component: () => import('@/views/student/Improvement.vue'), meta: { title: '改进建议' } }
    ]
  },
  {
    path: '/supervisor',
    component: () => import('@/layout/Layout.vue'),
    meta: { role: 'supervisor' },
    children: [
      { path: '', redirect: '/supervisor/dashboard' },
      { path: 'dashboard', component: () => import('@/views/supervisor/Dashboard.vue'), meta: { title: '质量监督总览' } },
      { path: 'evaluation', component: () => import('@/views/supervisor/Evaluation.vue'), meta: { title: '综合评估报告' } },
      { path: 'warnings', component: () => import('@/views/supervisor/Warnings.vue'), meta: { title: '预警管理' } },
      { path: 'improvement', component: () => import('@/views/supervisor/Improvement.vue'), meta: { title: '改进跟踪' } }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token')
  const role = localStorage.getItem('role')
  if (to.path === '/login') return next()
  if (!token) return next('/login')
  if (to.meta.role && to.meta.role !== role) {
    return next(`/${role}/dashboard`)
  }
  next()
})

export default router
