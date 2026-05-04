<template>
  <div class="mark-container" v-loading="loading">
    <div class="mark-header">
      <div class="title">批改试卷</div>
      <div class="info-bar">
        <div class="info-item">
          <span class="label">试卷名称：</span>
          <span class="value">{{ examInfo.paperName }}</span>
        </div>
        <div class="info-item">
          <span class="label">考生：</span>
          <span class="value">{{ examInfo.username }}</span>
        </div>
        <div class="info-item">
          <span class="label">考试用时：</span>
          <span class="value">{{ formatTime(examInfo.totalTime) }}</span>
        </div>
        <div class="info-item">
          <span class="label">当前得分：</span>
          <span class="value score-text">{{ currentTotalScore }} / {{ examInfo.totalScoreSetting }} 分</span>
        </div>
      </div>
    </div>

    <div class="mark-body">
      <div class="stat-bar">
        <el-row :gutter="20">
          <el-col :span="6">
            <div class="stat-card">
              <div class="stat-label">单选题</div>
              <div class="stat-value">{{ stats.single.total }} 题</div>
              <div class="stat-score">得分：{{ stats.single.score }} / {{ stats.single.totalScore }} 分</div>
            </div>
          </el-col>
          <el-col :span="6">
            <div class="stat-card">
              <div class="stat-label">多选题</div>
              <div class="stat-value">{{ stats.multiple.total }} 题</div>
              <div class="stat-score">得分：{{ stats.multiple.score }} / {{ stats.multiple.totalScore }} 分</div>
            </div>
          </el-col>
          <el-col :span="6">
            <div class="stat-card">
              <div class="stat-label">判断题</div>
              <div class="stat-value">{{ stats.judge.total }} 题</div>
              <div class="stat-score">得分：{{ stats.judge.score }} / {{ stats.judge.totalScore }} 分</div>
            </div>
          </el-col>
          <el-col :span="6">
            <div class="stat-card highlight">
              <div class="stat-label">填空题（待批改）</div>
              <div class="stat-value">{{ stats.fill.total }} 题</div>
              <div class="stat-score">得分：{{ stats.fill.score }} / {{ stats.fill.totalScore }} 分</div>
            </div>
          </el-col>
        </el-row>
      </div>

      <div class="questions-section">
        <h3 class="section-title">答题详情</h3>
        
        <div v-for="(answer, index) in answersList" :key="answer.id" class="answer-card">
          <div class="card-header">
            <span class="question-number">第{{ index + 1 }}题</span>
            <el-tag size="small" :type="getQuestionTypeTag(answer.question?.questionType)">
              {{ getQuestionTypeText(answer.question?.questionType) }}
            </el-tag>
            <span class="max-score">满分：{{ getQuestionScore(answer) }}分</span>
            
            <template v-if="answer.question?.questionType === 'FILL'">
              <el-tag v-if="answer.isMarked" type="success" size="small">已批改</el-tag>
              <el-tag v-else type="warning" size="small">待批改</el-tag>
            </template>
            <template v-else>
              <el-tag type="info" size="small">自动判分</el-tag>
            </template>
          </div>

          <div class="card-content">
            <div class="question-text">{{ answer.question?.questionText }}</div>
            
            <template v-if="answer.question?.options">
              <div class="options-list">
                <div v-for="(opt, optIndex) in parseOptions(answer.question.options)" :key="optIndex" class="option-item">
                  <span class="option-label">{{ String.fromCharCode(65 + optIndex) }}.</span>
                  <span>{{ opt.text }}</span>
                  <el-tag v-if="opt.checked" type="success" size="small">正确答案</el-tag>
                </div>
              </div>
            </template>

            <div class="answer-compare">
              <div class="compare-item user-answer">
                <div class="compare-label">考生答案</div>
                <div class="compare-value">
                  {{ formatUserAnswer(answer) }}
                </div>
              </div>
              <div class="compare-item correct-answer">
                <div class="compare-label">正确答案</div>
                <div class="compare-value">
                  {{ formatCorrectAnswer(answer) }}
                </div>
              </div>
            </div>

            <template v-if="answer.question?.analysis">
              <div class="analysis-section">
                <div class="analysis-label">题目解析</div>
                <div class="analysis-text">{{ answer.question.analysis }}</div>
              </div>
            </template>

            <div class="score-section">
              <template v-if="answer.question?.questionType === 'FILL'">
                <div class="manual-score">
                  <span class="label">教师评分：</span>
                  <el-input-number
                    v-model="markedScores[answer.id]"
                    :min="0"
                    :max="getQuestionScore(answer)"
                    :precision="0"
                    size="small"
                    :disabled="answer.isMarked"
                  />
                  <span class="unit">分</span>
                </div>
              </template>
              <template v-else>
                <div class="auto-score" :class="answer.isCorrect ? 'correct' : 'wrong'">
                  得分：{{ answer.score }} 分
                  <el-icon v-if="answer.isCorrect"><CircleCheck /></el-icon>
                  <el-icon v-else><CircleClose /></el-icon>
                </div>
              </template>
            </div>
          </div>
        </div>
      </div>
    </div>

    <div class="mark-footer">
      <div class="footer-info">
        <span>填空题共 <strong>{{ stats.fill.total }}</strong> 题</span>
        <span>已批改 <strong>{{ stats.fill.marked }}</strong> 题</span>
        <span>待批改 <strong>{{ stats.fill.total - stats.fill.marked }}</strong> 题</span>
      </div>
      <div class="footer-actions">
        <el-button size="large" @click="handleBack">
          返回
        </el-button>
        <el-button type="primary" size="large" @click="handleSubmitMark">
          提交批改
        </el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getExamRecord, markExam } from '@/api/exam'

const route = useRoute()
const router = useRouter()

const loading = ref(false)
const examInfo = ref({})
const answersList = ref([])
const markedScores = ref({})

const recordId = computed(() => route.params.recordId)

const stats = computed(() => {
  const result = {
    single: { total: 0, score: 0, totalScore: 0 },
    multiple: { total: 0, score: 0, totalScore: 0 },
    judge: { total: 0, score: 0, totalScore: 0 },
    fill: { total: 0, score: 0, totalScore: 0, marked: 0 }
  }
  
  answersList.value.forEach(answer => {
    const type = answer.question?.questionType
    const key = type?.toLowerCase()
    const score = getQuestionScore(answer)
    
    if (key && result[key]) {
      result[key].total++
      result[key].totalScore += score
      result[key].score += answer.score
      
      if (type === 'FILL' && answer.isMarked) {
        result[key].marked++
      }
    }
  })
  
  return result
})

const currentTotalScore = computed(() => {
  let total = 0
  answersList.value.forEach(answer => {
    if (answer.question?.questionType === 'FILL') {
      total += markedScores.value[answer.id] ?? answer.score ?? 0
    } else {
      total += answer.score ?? 0
    }
  })
  return total
})

function getQuestionTypeText(type) {
  const map = { SINGLE: '单选题', MULTIPLE: '多选题', FILL: '填空题', JUDGE: '判断题' }
  return map[type] || '未知'
}

function getQuestionTypeTag(type) {
  const map = { SINGLE: 'primary', MULTIPLE: 'success', FILL: 'warning', JUDGE: 'info' }
  return map[type] || 'info'
}

function getQuestionScore(answer) {
  if (!answer || !answer.question) return 0
  return answer.question.score || 2
}

function parseOptions(options) {
  try {
    return typeof options === 'string' ? JSON.parse(options) : options
  } catch (e) {
    return []
  }
}

function formatTime(seconds) {
  if (!seconds) return '-'
  const mins = Math.floor(seconds / 60)
  const secs = seconds % 60
  return `${mins}分${secs}秒`
}

function formatUserAnswer(answer) {
  if (!answer) return '未作答'
  const userAnswer = answer.userAnswer
  
  if (!userAnswer || userAnswer === '') {
    return '未作答'
  }
  
  if (answer.question?.questionType === 'MULTIPLE') {
    try {
      const arr = JSON.parse(userAnswer)
      return arr.length > 0 ? arr.join('、') : '未作答'
    } catch (e) {
      return userAnswer
    }
  }
  
  if (answer.question?.questionType === 'JUDGE') {
    return userAnswer === 'true' ? '正确' : '错误'
  }
  
  return userAnswer
}

function formatCorrectAnswer(answer) {
  if (!answer || !answer.question) return '-'
  
  const question = answer.question
  if (question.questionType === 'JUDGE') {
    return answer.correctAnswer === 'true' ? '正确' : '错误'
  }
  if (question.questionType === 'SINGLE' || question.questionType === 'MULTIPLE') {
    try {
      const opts = parseOptions(question.options)
      const correct = opts.filter(o => o.checked).map((o, i) => String.fromCharCode(65 + opts.indexOf(o))).join('、')
      return correct || answer.correctAnswer
    } catch (e) {
      return answer.correctAnswer
    }
  }
  return answer.correctAnswer
}

async function fetchData() {
  loading.value = true
  try {
    const res = await getExamRecord(recordId.value)
    if (res.code === 200) {
      examInfo.value = res.data
      answersList.value = res.data.answers || []
      
      answersList.value.forEach(answer => {
        markedScores.value[answer.id] = answer.score ?? 0
      })
    }
  } catch (error) {
    console.error('获取考试详情失败:', error)
    ElMessage.error('获取考试详情失败')
  } finally {
    loading.value = false
  }
}

function handleBack() {
  router.back()
}

async function handleSubmitMark() {
  const unmarkedCount = answersList.value.filter(a => 
    a.question?.questionType === 'FILL' && !a.isMarked
  ).length
  
  if (unmarkedCount > 0) {
    try {
      await ElMessageBox.confirm(`还有 ${unmarkedCount} 道填空题未批改，确定要提交吗？`, '提示', {
        type: 'warning',
        confirmButtonText: '确定提交',
        cancelButtonText: '继续批改'
      })
    } catch (e) {
      if (e === 'cancel') {
        return
      }
    }
  }
  
  const markedAnswers = answersList.value
    .filter(a => a.question?.questionType === 'FILL')
    .map(a => ({
      id: a.id,
      questionId: a.questionId,
      score: markedScores.value[a.id] ?? a.score ?? 0,
      isCorrect: (markedScores.value[a.id] ?? a.score ?? 0) > 0 ? 1 : 0,
      isMarked: 1
    }))
  
  try {
    await markExam({
      recordId: recordId.value,
      markedAnswers
    })
    
    ElMessage.success('批改成功！')
    router.push('/exam/result')
  } catch (error) {
    console.error('提交批改失败:', error)
    ElMessage.error(error.message || '提交批改失败')
  }
}

onMounted(() => {
  fetchData()
})
</script>

<style lang="scss" scoped>
.mark-container {
  min-height: 100vh;
  background: #f0f2f5;
  padding-bottom: 100px;
}

.mark-header {
  position: sticky;
  top: 0;
  z-index: 100;
  background: #fff;
  padding: 15px 30px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.1);
  
  .title {
    font-size: 18px;
    font-weight: bold;
    margin-bottom: 15px;
  }
  
  .info-bar {
    display: flex;
    flex-wrap: wrap;
    gap: 30px;
    
    .info-item {
      display: flex;
      align-items: center;
      
      .label {
        color: #999;
      }
      
      .value {
        color: #333;
        font-weight: bold;
        
        &.score-text {
          font-size: 16px;
          color: #409eff;
        }
      }
    }
  }
}

.mark-body {
  max-width: 1000px;
  margin: 20px auto;
  padding: 0 20px;
}

.stat-bar {
  margin-bottom: 20px;
  
  .stat-card {
    background: #fff;
    border-radius: 8px;
    padding: 15px;
    text-align: center;
    box-shadow: 0 2px 8px rgba(0,0,0,0.08);
    
    &.highlight {
      border: 2px solid #e6a23c;
      
      .stat-label {
        color: #e6a23c;
      }
    }
    
    .stat-label {
      color: #999;
      font-size: 13px;
      margin-bottom: 8px;
    }
    
    .stat-value {
      font-size: 20px;
      font-weight: bold;
      color: #333;
      margin-bottom: 5px;
    }
    
    .stat-score {
      font-size: 13px;
      color: #666;
    }
  }
}

.questions-section {
  .section-title {
    font-size: 16px;
    font-weight: bold;
    margin-bottom: 15px;
    padding-left: 10px;
    border-left: 4px solid #409eff;
  }
}

.answer-card {
  background: #fff;
  border-radius: 8px;
  margin-bottom: 20px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.08);
  
  .card-header {
    display: flex;
    align-items: center;
    gap: 15px;
    padding: 15px 20px;
    border-bottom: 1px solid #f0f0f0;
    
    .question-number {
      font-size: 16px;
      font-weight: bold;
      color: #409eff;
    }
    
    .max-score {
      color: #f56c6c;
    }
  }
  
  .card-content {
    padding: 20px;
    
    .question-text {
      font-size: 15px;
      line-height: 1.8;
      margin-bottom: 20px;
    }
    
    .options-list {
      margin-bottom: 20px;
      background: #f9f9f9;
      padding: 15px;
      border-radius: 4px;
      
      .option-item {
        display: flex;
        align-items: flex-start;
        gap: 8px;
        margin-bottom: 10px;
        
        &:last-child {
          margin-bottom: 0;
        }
        
        .option-label {
          font-weight: bold;
        }
      }
    }
    
    .answer-compare {
      display: flex;
      gap: 20px;
      margin-bottom: 20px;
      
      .compare-item {
        flex: 1;
        padding: 15px;
        border-radius: 4px;
        
        .compare-label {
          font-size: 13px;
          color: #999;
          margin-bottom: 8px;
        }
        
        .compare-value {
          font-size: 14px;
          line-height: 1.6;
          word-break: break-all;
        }
      }
      
      .user-answer {
        background: #fff7e6;
        border: 1px solid #ffd591;
      }
      
      .correct-answer {
        background: #f0f9eb;
        border: 1px solid #b7eb8f;
      }
    }
    
    .analysis-section {
      margin-bottom: 20px;
      padding: 15px;
      background: #fff7e6;
      border-left: 4px solid #e6a23c;
      border-radius: 0 4px 4px 0;
      
      .analysis-label {
        font-size: 13px;
        color: #e6a23c;
        font-weight: bold;
        margin-bottom: 5px;
      }
      
      .analysis-text {
        font-size: 14px;
        line-height: 1.6;
        color: #666;
      }
    }
    
    .score-section {
      padding-top: 15px;
      border-top: 1px solid #f0f0f0;
      
      .manual-score {
        display: flex;
        align-items: center;
        gap: 10px;
        
        .label {
          color: #666;
        }
        
        .unit {
          color: #999;
        }
      }
      
      .auto-score {
        font-size: 16px;
        font-weight: bold;
        display: flex;
        align-items: center;
        gap: 8px;
        
        &.correct {
          color: #67c23a;
        }
        
        &.wrong {
          color: #f56c6c;
        }
      }
    }
  }
}

.mark-footer {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  z-index: 100;
  background: #fff;
  box-shadow: 0 -2px 8px rgba(0,0,0,0.1);
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 15px 30px;
  
  .footer-info {
    display: flex;
    gap: 30px;
    
    span {
      color: #666;
      
      strong {
        color: #409eff;
        font-size: 16px;
      }
    }
  }
  
  .footer-actions {
    display: flex;
    gap: 15px;
  }
}
</style>
