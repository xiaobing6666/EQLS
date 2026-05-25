<template>
  <div>
    <el-alert v-for="w in warnings" :key="w.id" :type="w.warn_level===3?'error':'warning'"
      :title="w.warn_desc" show-icon :closable="false" style="margin-bottom:8px" />

    <el-row :gutter="16" style="margin-bottom:16px">
      <el-col :span="6">
        <el-card shadow="never" body-style="text-align:center;padding:20px">
          <div style="font-size:32px;font-weight:bold;color:#1a3a5c">{{ grades.length }}</div>
          <div style="color:#888;margin-top:4px">选修课程</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="never" body-style="text-align:center;padding:20px">
          <div style="font-size:32px;font-weight:bold;color:#67c23a">{{ avgScore }}</div>
          <div style="color:#888;margin-top:4px">平均成绩</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="never" body-style="text-align:center;padding:20px">
          <div style="font-size:32px;font-weight:bold;color:#409eff">{{ attendance.rate || 0 }}%</div>
          <div style="color:#888;margin-top:4px">总体出勤率</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="never" body-style="text-align:center;padding:20px">
          <div style="font-size:32px;font-weight:bold;color:#e6a23c">{{ comprehensiveScore }}</div>
          <div style="color:#888;margin-top:4px">综合评分</div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="16">
      <el-col :span="12">
        <el-card shadow="never" header="各科成绩">
          <el-table :data="grades" stripe size="small">
            <el-table-column prop="course_name" label="课程" />
            <el-table-column prop="total_score" label="综合分" width="80" />
            <el-table-column prop="grade_level" label="等级" width="60">
              <template #default="{row}">
                <el-tag :type="{'A':'success','B':'primary','C':'warning','D':'info','F':'danger'}[row.grade_level]" size="small">
                  {{ row.grade_level }}
                </el-tag>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card shadow="never" header="综合评估雷达图">
          <div ref="radarRef" style="height:280px"></div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue'
import * as echarts from 'echarts'
import { dashboardApi } from '@/api'
import { useUserStore } from '@/stores/user'

const userStore = useUserStore()
const grades = ref([])
const warnings = ref([])
const evalScores = ref([])
const attendance = ref({})
const radarRef = ref()
let radarChart = null

const avgScore = computed(() => {
  if (!grades.value.length) return 0
  return (grades.value.reduce((s, g) => s + Number(g.total_score), 0) / grades.value.length).toFixed(1)
})
const comprehensiveScore = computed(() => {
  const s = evalScores.value.find(e => e.dimension === '综合评分')
  return s ? s.score : '-'
})

onMounted(async () => {
  const data = await dashboardApi.student(userStore.userId)
  grades.value = data.grades || []
  warnings.value = (data.warnings || []).filter(w => w.status === 0)
  evalScores.value = data.evalScores || []
  attendance.value = data.attendance || {}

  const dims = evalScores.value.filter(s => s.dimension !== '综合评分')
  if (!dims.length) return

  requestAnimationFrame(() => {
    if (!radarRef.value) return
    radarChart = echarts.init(radarRef.value)
    radarChart.setOption({
      tooltip: { trigger: 'item' },
      radar: { indicator: dims.map(d => ({ name: d.dimension, max: 100 })) },
      series: [{ type: 'radar', data: [{ value: dims.map(d => Number(d.score)), name: '我的评估',
        areaStyle: { color: 'rgba(64,158,255,0.2)' }, lineStyle: { color: '#409eff' },
        label: { show: true, fontSize: 12 } }] }]
    })
  })
})

onUnmounted(() => { radarChart?.dispose(); radarChart = null })
</script>
