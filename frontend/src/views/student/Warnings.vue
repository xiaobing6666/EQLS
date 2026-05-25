<template>
  <el-card shadow="never" header="我的预警信息">
    <el-empty v-if="!list.length && !loading" description="暂无预警信息，保持继续努力！" />
    <el-table :data="list" stripe size="small" v-loading="loading">
      <el-table-column prop="warn_type" label="类型" width="100">
        <template #default="{row}">
          {{ { grade: '成绩预警', attendance: '出勤预警', comprehensive: '综合预警' }[row.warn_type] }}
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
          <el-tag :type="row.status===0?'info':'success'" size="small">
            {{ row.status === 0 ? '待处理' : '已处理' }}
          </el-tag>
        </template>
      </el-table-column>
    </el-table>
  </el-card>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { warningApi } from '@/api'
import { useUserStore } from '@/stores/user'

const userStore = useUserStore()
const list = ref([])
const loading = ref(false)
onMounted(async () => {
  loading.value = true
  list.value = await warningApi.byStudent(userStore.userId).finally(() => loading.value = false)
})
</script>
