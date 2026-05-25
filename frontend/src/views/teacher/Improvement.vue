<template>
  <el-card shadow="never" header="改进建议">
    <div style="margin-bottom:16px;display:flex;gap:12px;align-items:center;flex-wrap:wrap">
      <el-button type="primary" icon="Plus" size="small" @click="dialogVisible=true">提交建议</el-button>
      <el-select v-model="tab" style="width:160px" @change="load">
        <el-option label="收到的建议（针对我）" value="received" />
        <el-option label="我提交的建议" value="mine" />
      </el-select>
    </div>
    <el-table :data="list" stripe size="small" v-loading="loading">
      <el-table-column prop="creator_name" label="创建人" width="90" />
      <el-table-column prop="target_type" label="对象" width="80">
        <template #default="{row}">
          <el-tag size="small">{{ {teacher:'教师',course:'课程',student:'学生'}[row.target_type] }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="target_name" label="对象名" width="100" />
      <el-table-column prop="category" label="类别" width="120" />
      <el-table-column prop="content" label="建议内容" show-overflow-tooltip />
      <el-table-column prop="status" label="状态" width="100">
        <template #default="{row}">
          <el-tag :type="['warning','success','info'][row.status]" size="small">
            {{ ['待采纳','已采纳','已忽略'][row.status] }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="180">
        <template #default="{row}">
          <template v-if="row.status===0 && tab==='received'">
            <el-button type="success" size="small" @click="update(row,1)">采纳</el-button>
            <el-button size="small" @click="update(row,2)">忽略</el-button>
          </template>
          <el-button v-if="tab==='mine'" type="danger" size="small" icon="Delete" @click="del(row)" />
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="dialogVisible" title="提交改进建议" width="500px">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="90px">
        <el-form-item label="对象类型" prop="targetType">
          <el-radio-group v-model="form.targetType">
            <el-radio label="student">学生</el-radio>
            <el-radio label="course">课程</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="对象" prop="targetId">
          <el-select v-model="form.targetId" style="width:100%" filterable>
            <el-option v-for="o in optionsForTarget" :key="o.id" :label="o.label" :value="o.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="类别" prop="category"><el-input v-model="form.category" /></el-form-item>
        <el-form-item label="建议内容" prop="content">
          <el-input v-model="form.content" type="textarea" :rows="4" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible=false">取消</el-button>
        <el-button type="primary" @click="submit" :loading="saving">提交</el-button>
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
const tab = ref('received')
const students = ref([])
const courses = ref([])

const form = reactive({ targetType:'student', targetId:null, category:'', content:'' })
const rules = {
  targetType: [{ required: true }],
  targetId: [{ required: true, message: '请选择对象', trigger: 'change' }],
  category: [{ required: true, message: '请输入类别', trigger: 'blur' }],
  content: [{ required: true, message: '请输入建议内容', trigger: 'blur' }]
}

const optionsForTarget = computed(() => {
  if (form.targetType === 'student') return students.value.map(s => ({ id: s.id, label: `${s.real_name}（${s.student_no || ''}）` }))
  return courses.value.map(c => ({ id: c.id, label: c.course_name }))
})

async function load() {
  loading.value = true
  // 收到的：type=teacher target_id=我的userId; 我的：creator_id=我的userId
  const params = tab.value === 'received'
    ? { targetType: 'teacher', targetId: userStore.userId }
    : { creatorId: userStore.userId }
  list.value = await improvementApi.list(params).finally(() => loading.value = false)
}

onMounted(async () => {
  await load()
  ;[students.value, courses.value] = await Promise.all([userApi.students(), courseApi.list()])
})

async function update(row, status) {
  await improvementApi.updateStatus(row.id, status)
  row.status = status
  ElMessage.success('已更新')
}

async function del(row) {
  await ElMessageBox.confirm('确认删除？', '提示', { type: 'warning' })
  await improvementApi.delete(row.id)
  ElMessage.success('已删除')
  await load()
}

async function submit() {
  await formRef.value.validate()
  saving.value = true
  try {
    await improvementApi.add({
      ...form, status: 0,
      creatorId: userStore.userId, creatorRole: 'teacher'
    })
    ElMessage.success('提交成功')
    dialogVisible.value = false
    Object.assign(form, { targetType:'student', targetId:null, category:'', content:'' })
    await load()
  } finally { saving.value = false }
}
</script>
