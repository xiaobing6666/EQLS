<template>
  <el-row :gutter="16">
    <el-col :span="8" v-for="c in list" :key="c.id" style="margin-bottom:16px">
      <el-card shadow="hover">
        <template #header>
          <div style="font-weight:bold;color:#1a3a5c">{{ c.course_name }}</div>
        </template>
        <el-descriptions :column="1" size="small">
          <el-descriptions-item label="课程代码">{{ c.course_code }}</el-descriptions-item>
          <el-descriptions-item label="类别">{{ c.category }}</el-descriptions-item>
          <el-descriptions-item label="学分">{{ c.credit }}</el-descriptions-item>
          <el-descriptions-item label="学期">{{ c.semester }}</el-descriptions-item>
        </el-descriptions>
      </el-card>
    </el-col>
  </el-row>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { courseApi } from '@/api'
import { useUserStore } from '@/stores/user'

const list = ref([])
const userStore = useUserStore()
onMounted(async () => {
  list.value = await courseApi.byTeacher(userStore.userId)
})
</script>
