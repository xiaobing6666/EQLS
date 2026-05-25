<template>
  <el-card shadow="never" header="预警管理">
    <el-table :data="list" stripe size="small" v-loading="loading">
      <el-table-column prop="student_name" label="学生" width="90" />
      <el-table-column prop="student_no" label="学号" width="110" />
      <el-table-column prop="class_name" label="班级" width="110" />
      <el-table-column prop="warn_type" label="类型" width="100">
        <template #default="{row}">
          {{ { grade:'成绩',attendance:'出勤',comprehensive:'综合' }[row.warn_type] }}预警
        </template>
      </el-table-column>
      <el-table-column prop="warn_level" label="等级" width="90">
        <template #default="{row}">
          <el-tag :type="row.warn_level===1?'warning':'danger'" size="small">
            {{ ['','轻度','中度','重度'][row.warn_level] }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="warn_desc" label="描述" show-overflow-tooltip />
      <el-table-column prop="status" label="状态" width="90">
        <template #default="{row}">
          <el-tag :type="row.status?'success':'info'" size="small">{{ row.status?'已处理':'未处理' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="80">
        <template #default="{row}">
          <el-button v-if="!row.status" type="primary" size="small" @click="openHandle(row)">处理</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="dialogVisible" title="处理预警" width="480px">
      <el-form :model="form" label-width="80px">
        <el-form-item label="处理意见">
          <el-input v-model="form.handleNote" type="textarea" :rows="4" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible=false">取消</el-button>
        <el-button type="primary" @click="submitHandle">确认</el-button>
      </template>
    </el-dialog>
  </el-card>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { warningApi } from '@/api'
import { useUserStore } from '@/stores/user'
import { ElMessage } from 'element-plus'

const userStore = useUserStore()
const list = ref([])
const loading = ref(false)
const dialogVisible = ref(false)
const currentRow = ref(null)
const form = ref({ handleNote: '' })

onMounted(async () => {
  loading.value = true
  list.value = await warningApi.list().finally(() => loading.value = false)
})

function openHandle(row) {
  currentRow.value = row
  form.value.handleNote = ''
  dialogVisible.value = true
}

async function submitHandle() {
  await warningApi.handle(currentRow.value.id, { handlerId: userStore.userId, handleNote: form.value.handleNote })
  currentRow.value.status = 1
  dialogVisible.value = false
  ElMessage.success('已处理')
}
</script>
