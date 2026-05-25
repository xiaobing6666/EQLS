<template>
  <el-card shadow="never" header="考勤管理">
    <div style="margin-bottom:16px;display:flex;gap:12px;align-items:center">
      <el-select v-model="selectedCourse" placeholder="请选择课程" style="width:220px" @change="loadAttendance">
        <el-option v-for="c in courses" :key="c.id" :label="c.course_name" :value="c.id" />
      </el-select>
      <el-button type="primary" icon="Plus" :disabled="!selectedCourse" @click="openAdd">登记考勤</el-button>
    </div>

    <el-table :data="list" stripe size="small" v-loading="loading">
      <el-table-column prop="student_name" label="姓名" width="90" />
      <el-table-column prop="student_no" label="学号" width="110" />
      <el-table-column prop="total" label="总课次" width="80" />
      <el-table-column prop="attended" label="出勤" width="70" />
      <el-table-column prop="absent" label="缺勤次数" width="100">
        <template #default="{row}">
          <el-tag v-if="Number(row.absent)>0" type="danger" size="small">{{ row.absent }}次</el-tag>
          <el-tag v-else type="success" size="small">0次</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="late" label="迟到" width="70" />
      <el-table-column prop="leave_count" label="请假" width="70" />
      <el-table-column prop="rate" label="出勤率">
        <template #default="{row}">
          <el-progress :percentage="Number(row.rate)"
            :color="row.rate>=90?'#67c23a':row.rate>=70?'#e6a23c':'#f56c6c'" />
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="dialogVisible" title="登记考勤" width="500px">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="90px">
        <el-form-item label="日期" prop="attendDate">
          <el-date-picker v-model="form.attendDate" type="date" value-format="YYYY-MM-DD" style="width:100%" />
        </el-form-item>
        <el-form-item label="学生" prop="studentId">
          <el-select v-model="form.studentId" placeholder="选择学生" filterable style="width:100%">
            <el-option v-for="s in courseStudents" :key="s.student_id"
                       :label="`${s.student_name} (${s.student_no})`" :value="s.student_id" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="form.status">
            <el-radio :label="1">出勤</el-radio>
            <el-radio :label="0">缺勤</el-radio>
            <el-radio :label="2">请假</el-radio>
            <el-radio :label="3">迟到</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible=false">取消</el-button>
        <el-button type="primary" @click="submit" :loading="saving">保存</el-button>
      </template>
    </el-dialog>
  </el-card>
</template>

<script setup>
import { ref, onMounted, reactive } from 'vue'
import { courseApi, attendanceApi } from '@/api'
import { useUserStore } from '@/stores/user'
import { ElMessage } from 'element-plus'

const userStore = useUserStore()
const courses = ref([])
const selectedCourse = ref(null)
const list = ref([])
const loading = ref(false)
const dialogVisible = ref(false)
const saving = ref(false)
const formRef = ref()
const courseStudents = ref([])

const form = reactive({ studentId: null, attendDate: new Date().toISOString().slice(0,10), status: 1 })
const rules = {
  attendDate: [{ required: true, message: '请选日期', trigger: 'change' }],
  studentId: [{ required: true, message: '请选学生', trigger: 'change' }]
}

onMounted(async () => {
  courses.value = await courseApi.byTeacher(userStore.userId)
})

async function loadAttendance() {
  loading.value = true
  list.value = await attendanceApi.byCourse(selectedCourse.value).finally(() => loading.value = false)
  courseStudents.value = list.value
}

function openAdd() {
  Object.assign(form, { studentId: null, attendDate: new Date().toISOString().slice(0,10), status: 1 })
  dialogVisible.value = true
}

async function submit() {
  await formRef.value.validate()
  saving.value = true
  try {
    await attendanceApi.add({
      studentId: form.studentId, courseId: selectedCourse.value,
      attendDate: form.attendDate, status: form.status, semester: '2025-2026-2'
    })
    ElMessage.success('登记成功')
    dialogVisible.value = false
    await loadAttendance()
  } finally { saving.value = false }
}
</script>
