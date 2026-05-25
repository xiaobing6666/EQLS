<template>
  <el-card shadow="never" header="我的成绩">
    <el-table :data="list" stripe size="small" v-loading="loading">
      <el-table-column prop="course_name" label="课程名称" />
      <el-table-column prop="usual_score" label="平时成绩" width="100" />
      <el-table-column prop="exam_score" label="期末成绩" width="100" />
      <el-table-column prop="total_score" label="综合成绩" width="100">
        <template #default="{row}"><b>{{ row.total_score }}</b></template>
      </el-table-column>
      <el-table-column prop="grade_level" label="等级" width="80">
        <template #default="{row}">
          <el-tag :type="{'A':'success','B':'primary','C':'warning','D':'info','F':'danger'}[row.grade_level]">
            {{ row.grade_level }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="semester" label="学期" width="130" />
    </el-table>
  </el-card>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { gradeApi } from '@/api'
import { useUserStore } from '@/stores/user'

const userStore = useUserStore()
const list = ref([])
const loading = ref(false)
onMounted(async () => {
  loading.value = true
  list.value = await gradeApi.byStudent(userStore.userId).finally(() => loading.value = false)
})
</script>
