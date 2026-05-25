<template>
  <div>
    <el-row :gutter="16" style="margin-bottom:16px">
      <el-col :span="8">
        <el-card shadow="never" header="我的课程">
          <div v-for="c in courses" :key="c.id" style="padding:8px 0;border-bottom:1px solid #f0f0f0">
            <div style="font-weight:bold;color:#1a3a5c">{{ c.course_name }}</div>
            <div style="font-size:12px;color:#888">{{ c.course_code }} · {{ c.category }} · {{ c.credit }}学分</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="16">
        <el-card shadow="never" header="各课程学生平均分">
          <div ref="barRef" style="height:240px"></div>
        </el-card>
      </el-col>
    </el-row>
    <el-row :gutter="16">
      <el-col :span="12">
        <el-card shadow="never" header="我的教学评估">
          <div ref="radarRef" style="height:280px"></div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card shadow="never" header="评估维度详情">
          <el-descriptions :column="1" border size="small">
            <el-descriptions-item v-for="s in evalScores" :key="s.dimension" :label="s.dimension">
              <el-progress :percentage="s.score" :color="s.score>=85?'#67c23a':s.score>=75?'#409eff':'#e6a23c'" />
            </el-descriptions-item>
          </el-descriptions>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import * as echarts from 'echarts'
import { dashboardApi } from '@/api'
import { useUserStore } from '@/stores/user'

const userStore = useUserStore()
const courses = ref([])
const evalScores = ref([])
const barRef = ref()
const radarRef = ref()
let barChart = null
let radarChart = null

onMounted(async () => {
  const data = await dashboardApi.teacher(userStore.userId)
  courses.value = data.courses || []
  evalScores.value = data.evalScores || []
  const stats = data.courseStats || []
  const dims = evalScores.value.filter(s => s.dimension !== '综合评分')

  requestAnimationFrame(() => {
    if (barRef.value) {
      barChart = echarts.init(barRef.value)
      barChart.setOption({
        tooltip: { trigger: 'axis' },
        xAxis: { type: 'category', data: stats.map(s => s.course_name) },
        yAxis: { type: 'value', min: 60, max: 100 },
        series: [{ type: 'bar', data: stats.map(s => Number(s.avg_score).toFixed(1)),
          itemStyle: { color: '#1a3a5c' }, label: { show: true, position: 'top' } }]
      })
    }
    if (radarRef.value && dims.length) {
      radarChart = echarts.init(radarRef.value)
      radarChart.setOption({
        tooltip: { trigger: 'item' },
        radar: { indicator: dims.map(d => ({ name: d.dimension, max: 100 })) },
        series: [{ type: 'radar', data: [{ value: dims.map(d => Number(d.score)), name: '我的评分',
          areaStyle: { color: 'rgba(26,58,92,0.2)' }, lineStyle: { color: '#1a3a5c' },
          label: { show: true, fontSize: 12 } }] }]
      })
    }
  })
})

onUnmounted(() => {
  barChart?.dispose(); barChart = null
  radarChart?.dispose(); radarChart = null
})
</script>
