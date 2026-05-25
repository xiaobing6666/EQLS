<template>
  <el-card shadow="never">
    <el-tabs v-model="tab" @tab-click="load">
      <el-tab-pane label="教师评估" name="teacher">
        <el-table :data="teacherList" stripe size="small" v-loading="loading">
          <el-table-column prop="teacher_name" label="教师" width="90" />
          <el-table-column prop="department" label="学院" />
          <el-table-column prop="dimension" label="评估维度" width="120" />
          <el-table-column prop="score" label="评分">
            <template #default="{row}">
              <el-progress :percentage="Number(row.score)" :color="row.score>=85?'#67c23a':row.score>=75?'#409eff':'#e6a23c'" />
            </template>
          </el-table-column>
          <el-table-column prop="score" label="" width="60"><template #default="{row}"><b>{{ row.score }}</b></template></el-table-column>
        </el-table>
      </el-tab-pane>
      <el-tab-pane label="课程评估" name="course">
        <el-table :data="courseList" stripe size="small" v-loading="loading">
          <el-table-column prop="course_name" label="课程" />
          <el-table-column prop="dimension" label="维度" width="120" />
          <el-table-column prop="score" label="评分">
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

const tab = ref('teacher')
const loading = ref(false)
const teacherList = ref([])
const courseList = ref([])

async function load({ props } = {}) {
  const t = props?.name || tab.value
  loading.value = true
  if (t === 'teacher' && !teacherList.value.length) {
    teacherList.value = await evaluationApi.teachers('2025-2026-2').finally(() => loading.value = false)
  } else if (t === 'course' && !courseList.value.length) {
    courseList.value = await evaluationApi.courses('2025-2026-2').finally(() => loading.value = false)
  } else {
    loading.value = false
  }
}

onMounted(() => load())
</script>
