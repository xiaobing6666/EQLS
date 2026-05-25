<template>
  <el-card shadow="never" header="课程管理">
    <div style="margin-bottom:16px">
      <el-button type="primary" icon="Plus" @click="openAdd">新增课程</el-button>
    </div>
    <el-table :data="list" stripe border size="small" v-loading="loading">
      <el-table-column type="index" width="50" />
      <el-table-column prop="course_name" label="课程名称" />
      <el-table-column prop="course_code" label="课程代码" width="110" />
      <el-table-column prop="teacher_name" label="主讲教师" width="100" />
      <el-table-column prop="department" label="学院" />
      <el-table-column prop="credit" label="学分" width="70" />
      <el-table-column prop="category" label="类别" width="80">
        <template #default="{row}">
          <el-tag :type="row.category==='必修'?'danger':'success'" size="small">{{ row.category }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="semester" label="学期" width="120" />
      <el-table-column label="操作" width="160" fixed="right">
        <template #default="{row}">
          <el-button size="small" @click="openEdit(row)">编辑</el-button>
          <el-button size="small" type="danger" @click="handleDelete(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="dialogVisible" :title="editing?'编辑课程':'新增课程'" width="480px">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
        <el-form-item label="课程名称" prop="courseName"><el-input v-model="form.courseName" /></el-form-item>
        <el-form-item label="课程代码" prop="courseCode"><el-input v-model="form.courseCode" /></el-form-item>
        <el-form-item label="主讲教师">
          <el-select v-model="form.teacherId" style="width:100%" clearable>
            <el-option v-for="t in teachers" :key="t.id" :label="t.real_name" :value="t.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="学分">
          <el-input-number v-model="form.credit" :min="0.5" :max="10" :step="0.5" />
        </el-form-item>
        <el-form-item label="类别">
          <el-radio-group v-model="form.category">
            <el-radio label="必修" /><el-radio label="选修" />
          </el-radio-group>
        </el-form-item>
        <el-form-item label="学期"><el-input v-model="form.semester" /></el-form-item>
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
import { courseApi, userApi } from '@/api'
import { ElMessage, ElMessageBox } from 'element-plus'

const list = ref([])
const loading = ref(false)
const dialogVisible = ref(false)
const editing = ref(null)
const saving = ref(false)
const formRef = ref()
const teachers = ref([])

const form = reactive({ courseName:'', courseCode:'', teacherId:null, credit:3, category:'必修', semester:'2025-2026-2', status:1 })
const rules = {
  courseName: [{ required: true, message: '课程名称必填', trigger: 'blur' }],
  courseCode: [{ required: true, message: '课程代码必填', trigger: 'blur' }]
}

async function load() {
  loading.value = true
  list.value = await courseApi.list().finally(() => loading.value = false)
}
onMounted(async () => {
  await load()
  teachers.value = await userApi.teachers()
})

function openAdd() {
  editing.value = null
  Object.assign(form, { courseName:'', courseCode:'', teacherId:null, credit:3, category:'必修', semester:'2025-2026-2', status:1 })
  dialogVisible.value = true
}

function openEdit(row) {
  editing.value = row
  Object.assign(form, {
    courseName: row.course_name, courseCode: row.course_code,
    teacherId: row.teacher_id, credit: Number(row.credit), category: row.category,
    semester: row.semester, status: 1
  })
  dialogVisible.value = true
}

async function submit() {
  await formRef.value.validate()
  saving.value = true
  try {
    if (editing.value) await courseApi.update(editing.value.id, form)
    else await courseApi.add(form)
    ElMessage.success('保存成功')
    dialogVisible.value = false
    await load()
  } finally { saving.value = false }
}

async function handleDelete(row) {
  await ElMessageBox.confirm(`确认删除课程 ${row.course_name} ?`, '警告', { type: 'warning' })
  await courseApi.delete(row.id)
  ElMessage.success('删除成功')
  await load()
}
</script>
