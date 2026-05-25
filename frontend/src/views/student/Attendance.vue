<template>
  <div>
    <el-row :gutter="16" style="margin-bottom:16px">
      <el-col :span="6" v-for="item in statItems" :key="item.label">
        <el-card shadow="never" body-style="text-align:center;padding:20px">
          <div :style="{fontSize:'28px',fontWeight:'bold',color:item.color}">{{ item.value }}</div>
          <div style="color:#888;font-size:13px;margin-top:4px">{{ item.label }}</div>
        </el-card>
      </el-col>
    </el-row>
    <el-card shadow="never" header="近期考勤记录">
      <el-table :data="recent" stripe size="small" v-loading="loading">
        <el-table-column prop="attend_date" label="日期" width="120" />
        <el-table-column prop="course_name" label="课程" />
        <el-table-column prop="status" label="状态" width="90">
          <template #default="{row}">
            <el-tag :type="[null,'success','warning','info'][row.status] || 'danger'" size="small">
              {{ ['缺勤','出勤','请假','迟到'][row.status] }}
            </el-tag>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { attendanceApi } from '@/api'
import { useUserStore } from '@/stores/user'

const userStore = useUserStore()
const overall = ref({})
const recent = ref([])
const loading = ref(false)

const statItems = computed(() => [
  { label: '总课次', value: overall.value.total || 0, color: '#1a3a5c' },
  { label: '出勤次数', value: overall.value.attended || 0, color: '#67c23a' },
  { label: '出勤率', value: (overall.value.rate || 0) + '%', color: overall.value.rate >= 80 ? '#67c23a' : '#f56c6c' },
  { label: '缺勤次数', value: (overall.value.total || 0) - (overall.value.attended || 0), color: '#f56c6c' }
])

onMounted(async () => {
  loading.value = true
  const data = await attendanceApi.byStudent(userStore.userId).finally(() => loading.value = false)
  overall.value = data.overall || {}
  recent.value = data.recent || []
})
</script>
