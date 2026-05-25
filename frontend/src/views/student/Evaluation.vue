<template>
  <div>
    <el-row :gutter="16" style="margin-bottom:16px">
      <el-col :span="12">
        <el-card shadow="never" header="综合评估雷达图">
          <div ref="radarRef" style="height:320px"></div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card shadow="never" header="各维度评分详情">
          <el-descriptions :column="1" border>
            <el-descriptions-item v-for="s in scores" :key="s.dimension" :label="s.dimension">
              <div style="display:flex;align-items:center;gap:12px">
                <el-progress :percentage="Number(s.score)" style="flex:1"
                  :color="s.score>=90?'#67c23a':s.score>=80?'#409eff':s.score>=70?'#e6a23c':'#f56c6c'" />
                <b>{{ s.score }}</b>
              </div>
            </el-descriptions-item>
          </el-descriptions>
        </el-card>
      </el-col>
    </el-row>

    <el-card shadow="never" header="课程教学质量评价">
      <div style="margin-bottom:12px;color:#606266;font-size:13px">
        对已修课程提交教学质量评价，评价数据将用于计算教师和课程评估分数
      </div>
      <div style="margin-bottom:12px">
        <el-select v-model="selectedCourse" placeholder="选择课程" style="width:240px" @change="checkSubmitted">
          <el-option v-for="c in myCourses" :key="c.course_id" :label="c.course_name" :value="c.course_id" />
        </el-select>
      </div>
      <div v-if="selectedCourse">
        <div v-if="alreadySubmitted" style="color:#67c23a;padding:12px 0">
          <el-icon><CircleCheck /></el-icon> 您已提交过该课程评价，感谢反馈！
        </div>
        <el-form v-else :model="qForm" label-width="120px" style="max-width:500px">
          <el-form-item label="教学态度（教学）">
            <el-slider v-model="qForm.teachingScore" :min="0" :max="100" show-input />
          </el-form-item>
          <el-form-item label="课程内容">
            <el-slider v-model="qForm.contentScore" :min="0" :max="100" show-input />
          </el-form-item>
          <el-form-item label="互动效果">
            <el-slider v-model="qForm.interactionScore" :min="0" :max="100" show-input />
          </el-form-item>
          <el-form-item label="总体满意度">
            <el-slider v-model="qForm.overallScore" :min="0" :max="100" show-input />
          </el-form-item>
          <el-form-item label="评语（选填）">
            <el-input v-model="qForm.comment" type="textarea" :rows="3" placeholder="您的评价意见" />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="submitQuestionnaire" :loading="submitting">提交评价</el-button>
          </el-form-item>
        </el-form>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onUnmounted } from 'vue'
import * as echarts from 'echarts'
import { evaluationApi, gradeApi, questionnaireApi } from '@/api'
import { useUserStore } from '@/stores/user'
import { ElMessage } from 'element-plus'

const userStore = useUserStore()
const scores = ref([])
const radarRef = ref()
let radarChart = null
const myCourses = ref([])
const selectedCourse = ref(null)
const alreadySubmitted = ref(false)
const submitting = ref(false)
const qForm = reactive({ teachingScore: 80, contentScore: 80, interactionScore: 80, overallScore: 80, comment: '' })

async function checkSubmitted() {
  if (!selectedCourse.value) return
  alreadySubmitted.value = await questionnaireApi.check(selectedCourse.value, userStore.userId)
}

async function submitQuestionnaire() {
  submitting.value = true
  try {
    const res = await questionnaireApi.submit({
      courseId: selectedCourse.value,
      studentId: userStore.userId,
      teachingScore: qForm.teachingScore,
      contentScore: qForm.contentScore,
      interactionScore: qForm.interactionScore,
      overallScore: qForm.overallScore,
      comment: qForm.comment
    })
    if (res.code === 200) {
      ElMessage.success('评价提交成功，感谢您的反馈！')
      alreadySubmitted.value = true
    } else {
      ElMessage.warning(res.msg || '提交失败')
    }
  } finally { submitting.value = false }
}

onMounted(async () => {
  scores.value = await evaluationApi.studentDetail(userStore.userId, '2025-2026-2')
  const dims = scores.value.filter(s => s.dimension !== '综合评分')
  if (dims.length) {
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
  }

  // Load student's courses for questionnaire
  const grades = await gradeApi.byStudent(userStore.userId)
  const seen = new Set()
  myCourses.value = grades.filter(g => {
    if (seen.has(g.course_id)) return false
    seen.add(g.course_id)
    return true
  })
})

onUnmounted(() => { radarChart?.dispose(); radarChart = null })
</script>
