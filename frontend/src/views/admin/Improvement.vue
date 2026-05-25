<template>
  <el-card shadow="never" header="改进建议">
    <div style="margin-bottom:16px;display:flex;gap:12px;align-items:center;flex-wrap:wrap">
      <el-button type="primary" icon="Plus" @click="openAdd">新增建议</el-button>
      <el-select v-model="filterType" placeholder="对象类型" clearable style="width:120px" @change="load">
        <el-option label="教师" value="teacher" />
        <el-option label="课程" value="course" />
        <el-option label="学生" value="student" />
      </el-select>
      <el-select v-model="filterStatus" placeholder="状态" clearable style="width:120px" @change="load">
        <el-option label="待采纳" :value="0" />
        <el-option label="已采纳" :value="1" />
        <el-option label="已忽略" :value="2" />
      </el-select>
    </div>
    <el-table :data="list" stripe size="small" v-loading="loading">
      <el-table-column prop="creator_name" label="创建人" width="90" />
      <el-table-column prop="creator_role" label="角色" width="80">
        <template #default="{row}">
          <el-tag size="small" :type="{ admin:'danger', teacher:'success', student:'primary', supervisor:'warning' }[row.creator_role]">
            {{ { admin:'管理员', teacher:'教师', student:'学生', supervisor:'督导' }[row.creator_role] || '-' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="target_type" label="对象类型" width="90">
        <template #default="{row}">
          <el-tag size="small" type="info">{{ { teacher:'教师', course:'课程', student:'学生' }[row.target_type] }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="target_name" label="对象" width="100" />
      <el-table-column prop="category" label="类别" width="110" />
      <el-table-column prop="content" label="建议内容" show-overflow-tooltip />
      <el-table-column prop="status" label="状态" width="90">
        <template #default="{row}">
          <el-tag :type="['warning','success','info'][row.status]" size="small">
            {{ ['待采纳','已采纳','已忽略'][row.status] }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="180">
        <template #default="{row}">
          <template v-if="row.status===0">
            <el-button type="success" size="small" @click="updateStatus(row,1)">采纳</el-button>
            <el-button type="info" size="small" @click="updateStatus(row,2)">忽略</el-button>
          </template>
          <el-button type="danger" size="small" icon="Delete" @click="del(row)" style="margin-left:4px" />
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="dialogVisible" title="新增改进建议" width="500px">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="90px">
        <el-form-item label="对象类型" prop="targetType">
          <el-radio-group v-model="form.targetType">
            <el-radio label="teacher">教师</el-radio>
            <el-radio label="course">课程</el-radio>
            <el-radio label="student">学生</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="对象" prop="targetId">
          <el-select v-model="form.targetId" style="width:100%" filterable placeholder="选择具体对象">
            <el-option v-for="o in optionsForTarget" :key="o.id" :label="o.label" :value="o.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="类别" prop="category">
          <el-input v-model="form.category" placeholder="如：教学方法/课程内容/学习辅导" />
        </el-form-item>
        <el-form-item label="建议内容" prop="content">
          <el-input v-model="form.content" type="textarea" :rows="4" />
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
import { ref, computed, onMounted, reactive } from 'vue'
import { improvementApi, userApi, courseApi } from '@/api'
import { useUserStore } from '@/stores/user'
import { ElMessage, ElMessageBox } from 'element-plus'

const userStore = useUserStore()
const list = ref([])
const loading = ref(false)
const dialogVisible = ref(false)
const saving = ref(false)
const formRef = ref()
const filterType = ref(null)
const filterStatus = ref(null)

const teachers = ref([])
const students = ref([])
const courses = ref([])

const form = reactive({ targetType:'teacher', targetId:null, category:'', content:'' })
const rules = {
  targetType: [{ required: true }],
  targetId: [{ required: true, message: '请选择对象', trigger: 'change' }],
  category: [{ required: true, message: '请输入类别', trigger: 'blur' }],
  content: [{ required: true, message: '请输入建议内容', trigger: 'blur' }]
}

const optionsForTarget = computed(() => {
  if (form.targetType === 'teacher') return teachers.value.map(t => ({ id: t.id, label: `${t.real_name}（${t.teacher_no || '-'}）` }))
  if (form.targetType === 'student') return students.value.map(s => ({ id: s.id, label: `${s.real_name}（${s.student_no || '-'}）` }))
  return courses.value.map(c => ({ id: c.id, label: c.course_name }))
})

async function load() {
  loading.value = true
  list.value = await improvementApi.list({
    targetType: filterType.value || undefined,
    status: filterStatus.value !== null && filterStatus.value !== undefined ? filterStatus.value : undefined
  }).finally(() => loading.value = false)
}

onMounted(async () => {
  await load()
  ;[teachers.value, students.value, courses.value] = await Promise.all([
    userApi.teachers(), userApi.students(), courseApi.list()
  ])
})

async function updateStatus(row, status) {
  await improvementApi.updateStatus(row.id, status)
  row.status = status
  ElMessage.success('更新成功')
}

async function del(row) {
  await ElMessageBox.confirm('确认删除该建议？', '提示', { type: 'warning' })
  await improvementApi.delete(row.id)
  ElMessage.success('已删除')
  await load()
}

function openAdd() {
  Object.assign(form, { targetType:'teacher', targetId:null, category:'', content:'' })
  dialogVisible.value = true
}

async function submit() {
  await formRef.value.validate()
  saving.value = true
  try {
    await improvementApi.add({
      targetType: form.targetType, targetId: form.targetId,
      category: form.category, content: form.content, status: 0,
      creatorId: userStore.userId, creatorRole: 'admin'
    })
    ElMessage.success('添加成功')
    dialogVisible.value = false
    await load()
  } finally { saving.value = false }
}
</script>
