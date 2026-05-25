<template>
  <el-card shadow="never" header="学生预警信息">
    <div style="margin-bottom:12px;display:flex;gap:12px;align-items:center">
      <el-select v-model="filterStatus" placeholder="状态筛选" clearable style="width:120px" @change="load">
        <el-option label="未处理" :value="0" />
        <el-option label="已处理" :value="1" />
      </el-select>
      <el-select v-model="filterType" placeholder="类型筛选" clearable style="width:120px" @change="load">
        <el-option label="成绩预警" value="grade" />
        <el-option label="出勤预警" value="attendance" />
        <el-option label="综合预警" value="comprehensive" />
      </el-select>
    </div>
    <el-empty v-if="!filtered.length && !loading" description="暂无预警信息" />
    <el-table :data="filtered" stripe size="small" v-loading="loading">
      <el-table-column prop="student_name" label="学生" width="90" />
      <el-table-column prop="student_no" label="学号" width="110" />
      <el-table-column prop="class_name" label="班级" width="110" />
      <el-table-column prop="warn_type" label="类型" width="100">
        <template #default="{row}">
          {{ { grade:'成绩预警', attendance:'出勤预警', comprehensive:'综合预警' }[row.warn_type] }}
        </template>
      </el-table-column>
      <el-table-column prop="warn_level" label="等级" width="80">
        <template #default="{row}">
          <el-tag :type="row.warn_level===1?'warning':'danger'" size="small">
            {{ ['','轻度','中度','重度'][row.warn_level] }}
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
    </el-table>
  </el-card>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { warningApi } from '@/api'
import { useUserStore } from '@/stores/user'

const userStore = useUserStore()
const list = ref([])
const loading = ref(false)
const filterStatus = ref(null)
const filterType = ref(null)

const filtered = computed(() => list.value.filter(r => {
  if (filterStatus.value !== null && r.status !== filterStatus.value) return false
  if (filterType.value && r.warn_type !== filterType.value) return false
  return true
}))

async function load() {
  loading.value = true
  list.value = await warningApi.byTeacher(userStore.userId).finally(() => loading.value = false)
}

onMounted(load)
</script>
