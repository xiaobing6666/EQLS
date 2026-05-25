<template>
  <el-row :gutter="16">
    <el-col :span="12">
      <el-card shadow="never" header="我的教学评估雷达图">
        <div ref="radarRef" style="height:320px"></div>
      </el-card>
    </el-col>
    <el-col :span="12">
      <el-card shadow="never" header="改进建议">
        <el-empty v-if="!improvements.length" description="暂无改进建议" />
        <el-timeline v-else>
          <el-timeline-item v-for="item in improvements" :key="item.id"
            :type="item.status===0?'warning':item.status===1?'success':'info'"
            :timestamp="item.category">
            {{ item.content }}
            <el-tag size="small" :type="['warning','success','info'][item.status]" style="margin-left:8px">
              {{ ['待采纳','已采纳','已忽略'][item.status] }}
            </el-tag>
          </el-timeline-item>
        </el-timeline>
      </el-card>
    </el-col>
  </el-row>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import * as echarts from 'echarts'
import { evaluationApi, improvementApi } from '@/api'
import { useUserStore } from '@/stores/user'

const userStore = useUserStore()
const radarRef = ref()
const improvements = ref([])
let radarChart = null

onMounted(async () => {
  const [evalScores] = await Promise.all([
    evaluationApi.teacherDetail(userStore.userId, '2025-2026-2').catch(() => []),
    improvementApi.list({ targetType: 'teacher', targetId: userStore.userId })
      .then(r => { improvements.value = r || [] })
      .catch(() => {})
  ])
  const dims = (evalScores || []).filter(s => s.dimension !== '综合评分')
  if (!dims.length) return

  requestAnimationFrame(() => {
    if (!radarRef.value) return
    radarChart = echarts.init(radarRef.value)
    radarChart.setOption({
      tooltip: { trigger: 'item' },
      radar: { indicator: dims.map(d => ({ name: d.dimension, max: 100 })) },
      series: [{ type: 'radar', data: [{ value: dims.map(d => Number(d.score)), name: '我的评分',
        areaStyle: { color: 'rgba(26,58,92,0.2)' }, lineStyle: { color: '#1a3a5c' },
        label: { show: true, fontSize: 12 } }] }]
    })
  })
})

onUnmounted(() => { radarChart?.dispose(); radarChart = null })
</script>
