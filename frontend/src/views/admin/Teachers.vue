<template>
  <el-card shadow="never" header="教师管理">
    <div style="margin-bottom:16px">
      <el-button type="primary" icon="Plus" @click="openAdd">新增教师</el-button>
    </div>
    <el-table :data="list" stripe border size="small" v-loading="loading">
      <el-table-column type="index" width="50" />
      <el-table-column prop="real_name" label="姓名" width="90" />
      <el-table-column prop="teacher_no" label="工号" width="120" />
      <el-table-column prop="department" label="学院/部门" />
      <el-table-column prop="title" label="职称" width="100" />
      <el-table-column prop="phone" label="手机" width="130" />
      <el-table-column prop="email" label="邮箱" />
      <el-table-column label="操作" width="160" fixed="right">
        <template #default="{row}">
          <el-button size="small" @click="openEdit(row)">编辑</el-button>
          <el-button size="small" type="danger" @click="handleDelete(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="dialogVisible" :title="editing?'编辑教师':'新增教师'" width="480px">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="80px">
        <el-form-item label="账号" prop="username" v-if="!editing">
          <el-input v-model="form.username" />
        </el-form-item>
        <el-form-item label="密码" v-if="!editing">
          <el-input v-model="form.password" type="password" show-password placeholder="默认123456" />
        </el-form-item>
        <el-form-item label="姓名" prop="realName"><el-input v-model="form.realName" /></el-form-item>
        <el-form-item label="工号" prop="teacherNo"><el-input v-model="form.teacherNo" /></el-form-item>
        <el-form-item label="学院"><el-input v-model="form.department" /></el-form-item>
        <el-form-item label="职称">
          <el-select v-model="form.title" style="width:100%" clearable>
            <el-option label="教授" value="教授" />
            <el-option label="副教授" value="副教授" />
            <el-option label="讲师" value="讲师" />
            <el-option label="助教" value="助教" />
          </el-select>
        </el-form-item>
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
import { ref, onMounted, reactive } from 'vue'
import { userApi } from '@/api'
import { ElMessage, ElMessageBox } from 'element-plus'

const list = ref([])
const loading = ref(false)
const dialogVisible = ref(false)
const editing = ref(null)
const saving = ref(false)
const formRef = ref()

const form = reactive({ username:'', password:'123456', realName:'', teacherNo:'', department:'', title:'', phone:'', email:'' })
const rules = {
  username: [{ required: true, message: '账号必填', trigger: 'blur' }],
  realName: [{ required: true, message: '姓名必填', trigger: 'blur' }],
  teacherNo: [{ required: true, message: '工号必填', trigger: 'blur' }]
}

async function load() {
  loading.value = true
  list.value = await userApi.teachers().finally(() => loading.value = false)
}
onMounted(load)

function openAdd() {
  editing.value = null
  Object.assign(form, { username:'', password:'123456', realName:'', teacherNo:'', department:'', title:'', phone:'', email:'' })
  dialogVisible.value = true
}

function openEdit(row) {
  editing.value = row
  Object.assign(form, {
    username: row.username, realName: row.real_name, teacherNo: row.teacher_no,
    department: row.department, title: row.title, phone: row.phone, email: row.email
  })
  dialogVisible.value = true
}

async function submit() {
  await formRef.value.validate()
  saving.value = true
  try {
    if (editing.value) await userApi.updateTeacher(editing.value.id, form)
    else await userApi.addTeacher(form)
    ElMessage.success('保存成功')
    dialogVisible.value = false
    await load()
  } finally { saving.value = false }
}

async function handleDelete(row) {
  await ElMessageBox.confirm(`确认删除教师 ${row.real_name} ?`, '警告', { type: 'warning' })
  await userApi.delete(row.id)
  ElMessage.success('删除成功')
  await load()
}
</script>
