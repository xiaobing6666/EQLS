<template>
  <div>
    <el-row :gutter="16" style="margin-bottom:16px">
      <el-col :span="6" v-for="card in statCards" :key="card.label">
        <el-card shadow="never">
          <div style="display:flex;align-items:center;gap:16px">
            <el-icon :size="40" :style="{color: card.color}"><component :is="card.icon"/></el-icon>
            <div>
              <div style="font-size:28px;font-weight:bold;color:#1a3a5c">{{ card.value }}</div>
              <div style="color:#888;font-size:13px">{{ card.label }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="16" style="margin-bottom:16px">
      <el-col :span="16">
        <el-card shadow="never" header="各课程平均分排名">
          <div ref="barRef" style="height:280px"></div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="never" header="预警等级分布">
          <div ref="pieRef" style="height:280px"></div>
        </el-card>
      </el-col>
    </el-row>

    <el-card shadow="never">
      <template #header>
        <div style="display:flex;justify-content:space-between;align-items:center">
          <span>学生综合评分排名 Top 10</span>
          <el-button size="small" icon="Refresh" :loading="recomputing" @click="recomputeAll">刷新评估</el-button>
        </div>
      </template>
      <el-table :data="ranking" stripe size="small">
        <el-table-column type="index" label="排名" width="60" />
        <el-table-column prop="student_name" label="姓名" />
        <el-table-column prop="student_no" label="学号" />
        <el-table-column prop="class_name" label="班级" />
        <el-table-column prop="score" label="综合评分">
          <template #default="{row}">
            <el-tag :type="row.score>=90?'success':row.score>=80?'primary':row.score>=70?'warning':'danger'">
              {{ row.score }}
            </el-tag>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import * as echarts from 'echarts'
import { dashboardApi, evaluationApi } from '@/api'
import { ElMessage } from 'element-plus'

const recomputing = ref(false)
async function recomputeAll() {
  recomputing.value = true
  try {
    await evaluationApi.computeAll()
    ElMessage.success('已重算')
    const data = await dashboardApi.overview()
    ranking.value = data.studentRanking || []
  } finally { recomputing.value = false }
}

const statCards = ref([
  { label: '学生总数', value: 0, icon: 'User', color: '#409eff' },
  { label: '教师总数', value: 0, icon: 'Avatar', color: '#67c23a' },
  { label: '课程总数', value: 0, icon: 'Reading', color: '#e6a23c' },
  { label: '未处理预警', value: 0, icon: 'Warning', color: '#f56c6c' }
])
const ranking = ref([])
const barRef = ref()
const pieRef = ref()
let barChart = null
let pieChart = null

onMounted(async () => {
  const data = await dashboardApi.overview()
  statCards.value[0].value = data.studentCount
  statCards.value[1].value = data.teacherCount
  statCards.value[2].value = data.courseCount
  statCards.value[3].value = data.warnStats?.unhandled || 0
  ranking.value = data.studentRanking || []
  const courseRanking = data.courseRanking || []
  const ws = data.warnStats || {}

  requestAnimationFrame(() => {
    if (barRef.value) {
      barChart = echarts.init(barRef.value)
      barChart.setOption({
        tooltip: { trigger: 'axis' },
        xAxis: { type: 'category', data: courseRanking.map(c => c.course_name), axisLabel: { rotate: 20, fontSize: 11 } },
        yAxis: { type: 'value', min: 0, max: 100 },
        series: [{ type: 'bar', data: courseRanking.map(c => Number(c.avg_score).toFixed(1)),
          itemStyle: { color: '#1a3a5c' }, label: { show: true, position: 'top', fontSize: 11 } }]
      })
    }
    if (pieRef.value) {
      pieChart = echarts.init(pieRef.value)
      pieChart.setOption({
        tooltip: { trigger: 'item' },
        legend: { bottom: 0 },
        series: [{
          type: 'pie', radius: '65%',
          data: [
            { value: ws.level1 || 0, name: '轻度预警', itemStyle: { color: '#e6a23c' } },
            { value: ws.level2 || 0, name: '中度预警', itemStyle: { color: '#f56c6c' } },
            { value: ws.level3 || 0, name: '重度预警', itemStyle: { color: '#c0392b' } }
          ]
        }]
      })
    }
  })
})

onUnmounted(() => {
  barChart?.dispose(); barChart = null
  pieChart?.dispose(); pieChart = null
})
</script>
