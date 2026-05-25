<template>
  <el-card shadow="never" header="改进建议跟踪">
    <div style="margin-bottom:16px;display:flex;gap:12px">
      <el-select v-model="filterType" placeholder="对象类型" clearable style="width:150px" @change="loadList">
        <el-option label="教师" value="teacher" />
        <el-option label="课程" value="course" />
        <el-option label="学生" value="student" />
      </el-select>
      <el-select v-model="filterStatus" placeholder="状态" clearable style="width:130px" @change="filterList">
        <el-option label="待采纳" :value="0" />
        <el-option label="已采纳" :value="1" />
        <el-option label="已忽略" :value="2" />
      </el-select>
    </div>
    <el-table :data="filtered" stripe size="small" v-loading="loading">
      <el-table-column prop="target_type" label="对象" width="80">
        <template #default="{row}">
          <el-tag size="small">{{ { teacher:'教师',course:'课程',student:'学生' }[row.target_type] }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="category" label="类别" width="120" />
      <el-table-column prop="content" label="建议内容" show-overflow-tooltip />
      <el-table-column prop="status" label="状态" width="100">
        <template #default="{row}">
          <el-tag :type="['warning','success','info'][row.status]" size="small">
            {{ ['待采纳','已采纳','已忽略'][row.status] }}
          </el-tag>
        </template>
      </el-table-column>
    </el-table>
  </el-card>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { improvementApi } from '@/api'

const list = ref([])
const loading = ref(false)
const filterType = ref(null)
const filterStatus = ref(null)

const filtered = computed(() =>
  list.value.filter(i => filterStatus.value === null || i.status === filterStatus.value)
)

async function loadList() {
  loading.value = true
  const params = filterType.value ? { targetType: filterType.value } : undefined
  list.value = await improvementApi.list(params).finally(() => loading.value = false)
}

onMounted(loadList)
</script>
