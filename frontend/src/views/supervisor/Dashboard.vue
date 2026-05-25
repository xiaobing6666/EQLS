<template>
  <div>
    <el-row :gutter="16" style="margin-bottom:16px">
      <el-col :span="5" v-for="card in statCards" :key="card.label">
        <el-card shadow="never">
          <div style="text-align:center">
            <div :style="{fontSize:'30px',fontWeight:'bold',color:card.color}">{{ card.value }}</div>
            <div style="color:#888;font-size:13px;margin-top:4px">{{ card.label }}</div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="16" style="margin-bottom:16px">
      <el-col :span="12">
        <el-card shadow="never" header="教师教学评估">
          <el-table :data="teacherScores" stripe size="small">
            <el-table-column prop="teacher_name" label="教师" width="90" />
            <el-table-column prop="department" label="学院" />
            <el-table-column prop="dimension" label="维度" width="110" />
            <el-table-column prop="score" label="评分">
              <template #default="{row}">
                <el-tag :type="row.score>=85?'success':row.score>=75?'primary':'warning'" size="small">
                  {{ row.score }}
                </el-tag>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card shadow="never" header="未处理预警（重点关注）">
          <el-table :data="urgentWarnings" stripe size="small">
            <el-table-column prop="student_name" label="学生" width="80" />
            <el-table-column prop="class_name" label="班级" width="100" />
            <el-table-column prop="warn_level" label="等级" width="80">
              <template #default="{row}">
                <el-tag :type="row.warn_level===3?'danger':'warning'" size="small">
                  {{ ['','轻度','中度','重度'][row.warn_level] }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="warn_desc" label="描述" show-overflow-tooltip />
          </el-table>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { dashboardApi } from '@/api'

const data = ref({})
const statCards = computed(() => [
  { label: '学生总数', value: data.value.studentCount || 0, color: '#409eff' },
  { label: '教师总数', value: data.value.teacherCount || 0, color: '#67c23a' },
  { label: '未处理预警', value: data.value.warnStats?.unhandled || 0, color: '#f56c6c' },
  { label: '轻度预警', value: data.value.warnStats?.level1 || 0, color: '#e6a23c' },
  { label: '重度预警', value: data.value.warnStats?.level3 || 0, color: '#c0392b' }
])
const teacherScores = computed(() => data.value.teacherScores || [])
const urgentWarnings = computed(() => (data.value.allWarnings || []).filter(w => w.status === 0 && w.warn_level >= 2))

onMounted(async () => {
  data.value = await dashboardApi.supervisor()
})
</script>
