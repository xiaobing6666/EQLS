<template>
  <el-card shadow="never" header="预警管理">
    <div style="margin-bottom:12px;display:flex;gap:12px">
      <el-select v-model="filterStatus" placeholder="状态" clearable style="width:120px" @change="filterList">
        <el-option label="未处理" :value="0" />
        <el-option label="已处理" :value="1" />
      </el-select>
      <el-select v-model="filterType" placeholder="类型" clearable style="width:120px" @change="filterList">
        <el-option label="成绩预警" value="grade" />
        <el-option label="出勤预警" value="attendance" />
        <el-option label="综合预警" value="comprehensive" />
      </el-select>
      <el-select v-model="filterLevel" placeholder="等级" clearable style="width:120px" @change="filterList">
        <el-option label="轻度" :value="1" />
        <el-option label="中度" :value="2" />
        <el-option label="重度" :value="3" />
      </el-select>
    </div>
    <el-table :data="filtered" stripe size="small" v-loading="loading">
      <el-table-column prop="student_name" label="学生" width="90" />
      <el-table-column prop="student_no" label="学号" width="110" />
      <el-table-column prop="class_name" label="班级" width="110" />
      <el-table-column prop="warn_type" label="预警类型" width="100">
        <template #default="{row}">
          {{ { grade: '成绩预警', attendance: '出勤预警', comprehensive: '综合预警' }[row.warn_type] }}
        </template>
      </el-table-column>
      <el-table-column prop="warn_level" label="等级" width="90">
        <template #default="{row}">
          <el-tag :type="row.warn_level===1?'warning':row.warn_level===2?'danger':'danger'" size="small">
            {{ ['', '轻度', '中度', '重度'][row.warn_level] }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="warn_desc" label="描述" show-overflow-tooltip />
      <el-table-column prop="status" label="状态" width="90">
        <template #default="{row}">
          <el-tag :type="row.status===0?'info':'success'" size="small">
            {{ row.status === 0 ? '未处理' : '已处理' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="100">
        <template #default="{row}">
          <el-button v-if="row.status===0" type="primary" size="small" @click="handleWarning(row)">处理</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="dialogVisible" title="处理预警" width="480px">
      <el-form :model="form" label-width="80px">
        <el-form-item label="处理说明">
          <el-input v-model="form.handleNote" type="textarea" :rows="4" placeholder="请输入处理意见" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible=false">取消</el-button>
        <el-button type="primary" @click="submitHandle">确认处理</el-button>
      </template>
    </el-dialog>
  </el-card>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { warningApi } from '@/api'
import { useUserStore } from '@/stores/user'
import { ElMessage } from 'element-plus'

const list = ref([])
const loading = ref(false)
const dialogVisible = ref(false)
const currentRow = ref(null)
const form = ref({ handleNote: '' })
const userStore = useUserStore()
const filterStatus = ref(null)
const filterType = ref(null)
const filterLevel = ref(null)

const filtered = computed(() => list.value.filter(r => {
  if (filterStatus.value !== null && r.status !== filterStatus.value) return false
  if (filterType.value && r.warn_type !== filterType.value) return false
  if (filterLevel.value !== null && r.warn_level !== filterLevel.value) return false
  return true
}))

function filterList() { /* reactive via computed */ }

onMounted(async () => {
  loading.value = true
  list.value = await warningApi.list().finally(() => loading.value = false)
})

function handleWarning(row) {
  currentRow.value = row
  form.value.handleNote = ''
  dialogVisible.value = true
}

async function submitHandle() {
  await warningApi.handle(currentRow.value.id, { handlerId: userStore.userId, handleNote: form.value.handleNote })
  ElMessage.success('处理成功')
  dialogVisible.value = false
  currentRow.value.status = 1
}
</script>
