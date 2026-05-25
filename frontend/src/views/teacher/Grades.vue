<template>
  <el-card shadow="never" header="成绩管理">
    <div style="margin-bottom:16px;display:flex;gap:12px;align-items:center">
      <el-select v-model="selectedCourse" placeholder="请选择课程" style="width:220px" @change="loadGrades">
        <el-option v-for="c in courses" :key="c.id" :label="c.course_name" :value="c.id" />
      </el-select>
      <el-button type="primary" icon="Plus" @click="openAdd" :disabled="!selectedCourse">录入成绩</el-button>
    </div>

    <div v-if="stats" style="display:flex;gap:24px;margin-bottom:16px;padding:12px;background:#f5f7fa;border-radius:8px">
      <span>平均分：<b>{{ Number(stats.avg_score||0).toFixed(1) }}</b></span>
      <span>最高分：<b>{{ stats.max_score }}</b></span>
      <span>最低分：<b>{{ stats.min_score }}</b></span>
      <span>不及格：<b style="color:#f56c6c">{{ stats.count_f }}</b> 人</span>
    </div>

    <el-table :data="grades" stripe size="small" v-loading="loading">
      <el-table-column prop="student_name" label="姓名" width="90" />
      <el-table-column prop="student_no" label="学号" width="110" />
      <el-table-column prop="usual_score" label="平时分" width="90" />
      <el-table-column prop="exam_score" label="期末分" width="90" />
      <el-table-column prop="total_score" label="综合分" width="90">
        <template #default="{row}"><b>{{ row.total_score }}</b></template>
      </el-table-column>
      <el-table-column prop="grade_level" label="等级" width="70">
        <template #default="{row}">
          <el-tag :type="{'A':'success','B':'primary','C':'warning','D':'info','F':'danger'}[row.grade_level]" size="small">
            {{ row.grade_level || '-' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="80">
        <template #default="{row}">
          <el-button size="small" @click="openEdit(row)">编辑</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="dialogVisible" :title="editRow?'编辑成绩':'录入成绩'" width="450px">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="90px">
        <el-form-item label="学生" prop="studentId" v-if="!editRow">
          <el-select v-model="form.studentId" placeholder="选择学生" filterable style="width:100%">
            <el-option v-for="s in studentOptions" :key="s.id"
                       :label="`${s.real_name} (${s.student_no})`" :value="s.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="学生" v-else>
          <span>{{ editRow.student_name }} ({{ editRow.student_no }})</span>
        </el-form-item>
        <el-form-item label="平时成绩" prop="usualScore">
          <el-input-number v-model="form.usualScore" :min="0" :max="100" />
        </el-form-item>
        <el-form-item label="期末成绩" prop="examScore">
          <el-input-number v-model="form.examScore" :min="0" :max="100" />
        </el-form-item>
        <div style="color:#888;font-size:12px;margin-left:90px">综合分 = 平时×40% + 期末×60%</div>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible=false">取消</el-button>
        <el-button type="primary" @click="submitGrade" :loading="saving">保存</el-button>
      </template>
    </el-dialog>
  </el-card>
</template>

<script setup>
import { ref, computed, onMounted, reactive } from 'vue'
import { courseApi, gradeApi, userApi } from '@/api'
import { useUserStore } from '@/stores/user'
import { ElMessage } from 'element-plus'

const userStore = useUserStore()
const courses = ref([])
const selectedCourse = ref(null)
const grades = ref([])
const stats = ref(null)
const loading = ref(false)
const dialogVisible = ref(false)
const editRow = ref(null)
const saving = ref(false)
const formRef = ref()
const allStudents = ref([])

const form = reactive({ studentId: null, usualScore: 0, examScore: 0 })
const rules = {
  studentId: [{ required: true, message: '请选择学生', trigger: 'change' }]
}

const studentOptions = computed(() => {
  const enrolledIds = new Set(grades.value.map(g => g.student_id))
  return allStudents.value.filter(s => !enrolledIds.has(s.id))
})

onMounted(async () => {
  ;[courses.value, allStudents.value] = await Promise.all([
    courseApi.byTeacher(userStore.userId),
    userApi.students()
  ])
})

async function loadGrades() {
  loading.value = true
  grades.value = await gradeApi.byCourse(selectedCourse.value).finally(() => loading.value = false)
  stats.value = await gradeApi.courseStats(selectedCourse.value)
}

function openAdd() {
  editRow.value = null
  Object.assign(form, { studentId: null, usualScore: 0, examScore: 0 })
  dialogVisible.value = true
}

function openEdit(row) {
  editRow.value = row
  Object.assign(form, { studentId: row.student_id, usualScore: Number(row.usual_score), examScore: Number(row.exam_score) })
  dialogVisible.value = true
}

async function submitGrade() {
  await formRef.value.validate()
  saving.value = true
  try {
    if (editRow.value) {
      await gradeApi.update(editRow.value.id, { studentId: editRow.value.student_id, courseId: selectedCourse.value,
        semester: '2025-2026-2', usualScore: form.usualScore, examScore: form.examScore })
    } else {
      await gradeApi.add({ studentId: form.studentId, courseId: selectedCourse.value,
        semester: '2025-2026-2', usualScore: form.usualScore, examScore: form.examScore })
    }
    ElMessage.success('保存成功')
    dialogVisible.value = false
    await loadGrades()
  } finally { saving.value = false }
}
</script>
