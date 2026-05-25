<template>
  <el-card shadow="never" header="学生管理">
    <div style="margin-bottom:16px;display:flex;gap:12px">
      <el-input v-model="search" placeholder="搜索姓名/学号" style="width:240px" clearable />
      <el-button type="primary" icon="Plus" @click="openAdd">新增学生</el-button>
    </div>
    <el-table :data="filtered" stripe border size="small" v-loading="loading">
      <el-table-column type="index" width="50" />
      <el-table-column prop="real_name" label="姓名" width="90" />
      <el-table-column prop="student_no" label="学号" width="120" />
      <el-table-column prop="class_name" label="班级" />
      <el-table-column prop="major" label="专业" />
      <el-table-column prop="grade" label="年级" width="70" />
      <el-table-column prop="phone" label="手机" width="130" />
      <el-table-column prop="email" label="邮箱" />
      <el-table-column label="操作" width="160" fixed="right">
        <template #default="{row}">
          <el-button size="small" @click="openEdit(row)">编辑</el-button>
          <el-button size="small" type="danger" @click="handleDelete(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="dialogVisible" :title="editing?'编辑学生':'新增学生'" width="480px">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="80px">
        <el-form-item label="账号" prop="username" v-if="!editing">
          <el-input v-model="form.username" placeholder="登录账号" />
        </el-form-item>
        <el-form-item label="密码" v-if="!editing">
          <el-input v-model="form.password" type="password" show-password placeholder="默认123456" />
        </el-form-item>
        <el-form-item label="姓名" prop="realName"><el-input v-model="form.realName" /></el-form-item>
        <el-form-item label="学号" prop="studentNo"><el-input v-model="form.studentNo" /></el-form-item>
        <el-form-item label="班级">
          <el-select v-model="form.classId" placeholder="选择班级" clearable style="width:100%">
            <el-option v-for="c in classes" :key="c.id" :label="c.class_name" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="专业"><el-input v-model="form.major" /></el-form-item>
        <el-form-item label="年级"><el-input v-model="form.grade" /></el-form-item>
        <el-form-item label="手机"><el-input v-model="form.phone" /></el-form-item>
        <el-form-item label="邮箱"><el-input v-model="form.email" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible=false">取消</el-button>
        <el-button type="primary" @click="submit" :loading="saving">保存</el-button>
      </template>
    </el-dialog>
  </el-card>
</template>

<script setup>
import { ref, computed, onMounted, reactive } from 'vue'
import { userApi, classApi } from '@/api'
import { ElMessage, ElMessageBox } from 'element-plus'

const list = ref([])
const search = ref('')
const loading = ref(false)
const dialogVisible = ref(false)
const editing = ref(null)
const saving = ref(false)
const formRef = ref()
const classes = ref([])

const form = reactive({ username:'', password:'123456', realName:'', studentNo:'', classId:null, major:'', grade:'', phone:'', email:'' })
const rules = {
  username: [{ required: true, message: '账号必填', trigger: 'blur' }],
  realName: [{ required: true, message: '姓名必填', trigger: 'blur' }],
  studentNo: [{ required: true, message: '学号必填', trigger: 'blur' }]
}

const filtered = computed(() =>
  list.value.filter(s => !search.value ||
    s.real_name?.includes(search.value) || s.student_no?.includes(search.value))
)

async function load() {
  loading.value = true
  list.value = await userApi.students().finally(() => loading.value = false)
}

onMounted(async () => {
  await load()
  classes.value = await classApi.list()
})

function openAdd() {
  editing.value = null
  Object.assign(form, { username:'', password:'123456', realName:'', studentNo:'', classId:null, major:'', grade:'', phone:'', email:'' })
  dialogVisible.value = true
}

function openEdit(row) {
  editing.value = row
  Object.assign(form, {
    username: row.username, realName: row.real_name, studentNo: row.student_no,
    classId: row.class_id, major: row.major, grade: row.grade, phone: row.phone, email: row.email
  })
  dialogVisible.value = true
}

async function submit() {
  await formRef.value.validate()
  saving.value = true
  try {
    if (editing.value) {
      await userApi.updateStudent(editing.value.user_id || editing.value.id, form)
    } else {
      await userApi.addStudent(form)
    }
    ElMessage.success('保存成功')
    dialogVisible.value = false
    await load()
  } finally { saving.value = false }
}

async function handleDelete(row) {
  await ElMessageBox.confirm(`确认删除学生 ${row.real_name} ?`, '警告', { type: 'warning' })
  await userApi.delete(row.id)
  ElMessage.success('删除成功')
  await load()
}
</script>
