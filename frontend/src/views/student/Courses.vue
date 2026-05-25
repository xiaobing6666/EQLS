<template>
  <div>
    <el-card shadow="never" header="已选课程" style="margin-bottom:16px">
      <el-empty v-if="!myCourses.length" description="暂无已选课程" />
      <el-row :gutter="12" v-else>
        <el-col :span="8" v-for="c in myCourses" :key="c.id" style="margin-bottom:12px">
          <el-card shadow="hover">
            <div style="font-weight:bold;color:#1a3a5c">{{ c.course_name }}</div>
            <div style="font-size:12px;color:#888;margin-top:4px">
              {{ c.course_code }} · {{ c.credit }}学分 · {{ c.teacher_name || '-' }}
            </div>
            <el-tag :type="c.category==='必修'?'danger':'success'" size="small" style="margin-top:6px">
              {{ c.category }}
            </el-tag>
          </el-card>
        </el-col>
      </el-row>
    </el-card>

    <el-card shadow="never" header="可选选修课">
      <el-empty v-if="!electives.length" description="暂无可选课程" />
      <el-table v-else :data="electives" stripe size="small">
        <el-table-column prop="course_name" label="课程名称" />
        <el-table-column prop="course_code" label="课程代码" width="120" />
        <el-table-column prop="teacher_name" label="主讲教师" width="100" />
        <el-table-column prop="credit" label="学分" width="70" />
        <el-table-column prop="semester" label="学期" width="120" />
        <el-table-column label="操作" width="100">
          <template #default="{row}">
            <el-button type="primary" size="small" @click="enroll(row)">选课</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { courseApi } from '@/api'
import { useUserStore } from '@/stores/user'
import { ElMessage, ElMessageBox } from 'element-plus'

const userStore = useUserStore()
const myCourses = ref([])
const electives = ref([])

async function load() {
  ;[myCourses.value, electives.value] = await Promise.all([
    courseApi.byStudent(userStore.userId),
    courseApi.electives(userStore.userId)
  ])
}
onMounted(load)

async function enroll(row) {
  await ElMessageBox.confirm(`确认选修《${row.course_name}》?`, '提示', { type: 'info' })
  try {
    await courseApi.enroll(userStore.userId, row.id)
    ElMessage.success('选课成功')
    await load()
  } catch (e) {}
}
</script>
