<template>
  <el-card shadow="never">
    <div style="margin-bottom:12px;display:flex;justify-content:space-between;align-items:center">
      <span style="color:#606266;font-size:13px">基于成绩、出勤、问卷数据自动计算 5 维评估</span>
      <el-button type="primary" icon="Refresh" :loading="recomputing" @click="recomputeAll">重算全部评估</el-button>
    </div>
    <el-tabs v-model="activeTab" @tab-click="loadTab">
      <el-tab-pane label="学生综合评估" name="student">
        <el-table :data="studentList" stripe size="small" v-loading="loading">
          <el-table-column type="index" label="排名" width="60" />
          <el-table-column prop="student_name" label="姓名" width="90" />
          <el-table-column prop="student_no" label="学号" width="120" />
          <el-table-column prop="score" label="综合评分">
            <template #default="{row}">
              <el-progress :percentage="row.score" :color="scoreColor(row.score)" />
            </template>
          </el-table-column>
          <el-table-column prop="score" label="分值" width="70">
            <template #default="{row}"><b>{{ row.score }}</b></template>
          </el-table-column>
        </el-table>
      </el-tab-pane>

      <el-tab-pane label="教师评估" name="teacher">
        <el-table :data="teacherList" stripe size="small" v-loading="loading">
          <el-table-column prop="teacher_name" label="教师姓名" width="100" />
          <el-table-column prop="department" label="学院" />
          <el-table-column prop="dimension" label="评估维度" width="120" />
          <el-table-column prop="score" label="分值">
            <template #default="{row}">
              <el-tag :type="row.score>=85?'success':row.score>=75?'primary':'warning'">{{ row.score }}</el-tag>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>

      <el-tab-pane label="课程评估" name="course">
        <el-table :data="courseList" stripe size="small" v-loading="loading">
          <el-table-column prop="course_name" label="课程名称" />
          <el-table-column prop="dimension" label="评估维度" width="120" />
          <el-table-column prop="score" label="分值">
            <template #default="{row}">
              <el-tag :type="row.score>=85?'success':row.score>=75?'primary':'warning'">{{ row.score }}</el-tag>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>
    </el-tabs>
  </el-card>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { evaluationApi } from '@/api'
import { ElMessage } from 'element-plus'

const activeTab = ref('student')
const loading = ref(false)
const recomputing = ref(false)
const studentList = ref([])
const teacherList = ref([])
const courseList = ref([])

async function recomputeAll() {
  recomputing.value = true
  try {
    await evaluationApi.computeAll()
    ElMessage.success('已重算全部评估')
    studentList.value = []
    teacherList.value = []
    courseList.value = []
    await loadTab({ props: { name: activeTab.value } })
  } finally { recomputing.value = false }
}

const scoreColor = s => s >= 90 ? '#67c23a' : s >= 80 ? '#409eff' : s >= 70 ? '#e6a23c' : '#f56c6c'

async function loadTab({ props }) {
  const tab = props?.name || 'student'
  loading.value = true
  try {
    if (tab === 'student' && !studentList.value.length) {
      const r = await evaluationApi.students('2025-2026-2')
      studentList.value = r.ranking || []
    } else if (tab === 'teacher' && !teacherList.value.length) {
      teacherList.value = await evaluationApi.teachers('2025-2026-2')
    } else if (tab === 'course' && !courseList.value.length) {
      courseList.value = await evaluationApi.courses('2025-2026-2')
    }
  } finally { loading.value = false }
}

onMounted(() => loadTab({ props: { name: 'student' } }))
</script>
