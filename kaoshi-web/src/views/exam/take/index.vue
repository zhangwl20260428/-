<template>
  <div class="exam-container" v-loading="loading">
    <div class="exam-header">
      <div class="exam-title">{{ examInfo.paperName }}</div>
      <div class="exam-info">
        <div class="info-item">
          <span class="label">总分：</span>
          <span class="value">{{ examInfo.totalScore }}分</span>
        </div>
        <div class="info-item">
          <span class="label">时长：</span>
          <span class="value">{{ examInfo.duration }}分钟</span>
        </div>
        <div class="info-item timer-box">
          <span class="label">剩余时间：</span>
          <span class="timer" :class="{'timer-warning': remainingTime < 300}">
            {{ formatTime(remainingTime) }}
          </span>
        </div>
      </div>
    </div>

    <div class="exam-body">
      <div class="question-list">
        <div v-for="(question, index) in questions" :key="question.id" class="question-card">
          <div class="question-header">
            <span class="question-number">第{{ index + 1 }}题</span>
            <el-tag size="small" :type="getQuestionTypeTag(question.questionType)">
              {{ getQuestionTypeText(question.questionType) }}
            </el-tag>
            <span class="question-score">分值：{{ question.score }}分</span>
          </div>
          
          <div class="question-content">
            <div class="question-text">{{ question.questionText }}</div>
            
            <template v-if="question.questionType === 'SINGLE'">
              <div class="options-group">
                <el-radio-group v-model="answersMap[question.id]">
                  <div v-for="(opt, optIndex) in parseOptions(question.options)" :key="optIndex" class="option-item">
                    <el-radio :label="String.fromCharCode(65 + optIndex)">
                      <span class="option-label">{{ String.fromCharCode(65 + optIndex) }}.</span>
                      {{ opt.text }}
                    </el-radio>
                  </div>
                </el-radio-group>
              </div>
            </template>
            
            <template v-else-if="question.questionType === 'MULTIPLE'">
              <div class="options-group">
                <el-checkbox-group v-model="multiAnswersMap[question.id]">
                  <div v-for="(opt, optIndex) in parseOptions(question.options)" :key="optIndex" class="option-item">
                    <el-checkbox :label="String.fromCharCode(65 + optIndex)">
                      <span class="option-label">{{ String.fromCharCode(65 + optIndex) }}.</span>
                      {{ opt.text }}
                    </el-checkbox>
                  </div>
                </el-checkbox-group>
              </div>
            </template>
            
            <template v-else-if="question.questionType === 'JUDGE'">
              <div class="options-group">
                <el-radio-group v-model="answersMap[question.id]">
                  <el-radio label="true">正确</el-radio>
                  <el-radio label="false">错误</el-radio>
                </el-radio-group>
              </div>
            </template>
            
            <template v-else-if="question.questionType === 'FILL'">
              <div class="fill-group">
                <el-input
                  v-model="answersMap[question.id]"
                  type="textarea"
                  :rows="3"
                  placeholder="请输入答案"
                />
              </div>
            </template>
          </div>
        </div>
      </div>
    </div>

    <div class="exam-footer">
      <div class="answer-card">
        <div class="card-title">答题卡</div>
        <div class="card-content">
          <div class="card-section" v-for="(section, type) in answerCardSections" :key="type">
            <div class="section-title">{{ section.title }}</div>
            <div class="section-items">
              <div
                v-for="item in section.items"
                :key="item.index"
                class="answer-item"
                :class="{
                  'answered': isAnswered(item.questionId),
                  'current': currentIndex === item.index
                }"
                @click="scrollToQuestion(item.index)"
              >
                {{ item.index + 1 }}
              </div>
            </div>
          </div>
        </div>
      </div>
      <div class="submit-area">
        <div class="submit-info">
          <span>已答：<span class="answered-count">{{ answeredCount }}</span> / {{ questions.length }} 题</span>
        </div>
        <el-button type="primary" size="large" @click="handleSubmit">
          提交试卷
        </el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, onUnmounted, watch, nextTick } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getExamRecord, submitExam, startExam } from '@/api/exam'
import { getPaper } from '@/api/paper'

const route = useRoute()
const router = useRouter()

const loading = ref(false)
const examInfo = ref({})
const questions = ref([])
const answersMap = ref({})
const multiAnswersMap = ref({})
const currentIndex = ref(0)
const remainingTime = ref(0)
const timer = ref(null)
const examRecord = ref(null)

const recordId = computed(() => route.params.recordId)

const answerCardSections = computed(() => {
  const sections = {
    SINGLE: { title: '单选题', items: [] },
    MULTIPLE: { title: '多选题', items: [] },
    JUDGE: { title: '判断题', items: [] },
    FILL: { title: '填空题', items: [] }
  }
  
  questions.value.forEach((q, index) => {
    if (sections[q.questionType]) {
      sections[q.questionType].items.push({
        index,
        questionId: q.id
      })
    }
  })
  
  return sections
})

const answeredCount = computed(() => {
  let count = 0
  questions.value.forEach(q => {
    if (isAnswered(q.id)) {
      count++
    }
  })
  return count
})

function getQuestionTypeText(type) {
  const map = { SINGLE: '单选题', MULTIPLE: '多选题', FILL: '填空题', JUDGE: '判断题' }
  return map[type] || '未知'
}

function getQuestionTypeTag(type) {
  const map = { SINGLE: 'primary', MULTIPLE: 'success', FILL: 'warning', JUDGE: 'info' }
  return map[type] || 'info'
}

function parseOptions(options) {
  try {
    return typeof options === 'string' ? JSON.parse(options) : options
  } catch (e) {
    return []
  }
}

function formatTime(seconds) {
  const hours = Math.floor(seconds / 3600)
  const mins = Math.floor((seconds % 3600) / 60)
  const secs = seconds % 60
  
  if (hours > 0) {
    return `${String(hours).padStart(2, '0')}:${String(mins).padStart(2, '0')}:${String(secs).padStart(2, '0')}`
  }
  return `${String(mins).padStart(2, '0')}:${String(secs).padStart(2, '0')}`
}

function isAnswered(questionId) {
  const question = questions.value.find(q => q.id === questionId)
  if (!question) return false
  
  if (question.questionType === 'MULTIPLE') {
    return multiAnswersMap.value[questionId]?.length > 0
  }
  const answer = answersMap.value[questionId]
  return answer !== undefined && answer !== null && answer !== ''
}

function scrollToQuestion(index) {
  currentIndex.value = index
  nextTick(() => {
    const element = document.querySelectorAll('.question-card')[index]
    if (element) {
      element.scrollIntoView({ behavior: 'smooth', block: 'start' })
    }
  })
}

async function fetchExamData() {
  loading.value = true
  try {
    const recordRes = await getExamRecord(recordId.value)
    if (recordRes.code === 200) {
      examRecord.value = recordRes.data
      
      const paperRes = await getPaper(recordRes.data.paperId)
      if (paperRes.code === 200) {
        examInfo.value = paperRes.data
        questions.value = paperRes.data.questions || []
        
        remainingTime.value = examInfo.value.duration * 60
        
        questions.value.forEach(q => {
          answersMap.value[q.id] = ''
          multiAnswersMap.value[q.id] = []
        })
        
        if (recordRes.data.answers && recordRes.data.answers.length > 0) {
          recordRes.data.answers.forEach(answer => {
            if (answer.userAnswer) {
              const question = questions.value.find(q => q.id === answer.questionId)
              if (question) {
                if (question.questionType === 'MULTIPLE') {
                  try {
                    multiAnswersMap.value[answer.questionId] = JSON.parse(answer.userAnswer)
                  } catch (e) {
                    multiAnswersMap.value[answer.questionId] = []
                  }
                } else {
                  answersMap.value[answer.questionId] = answer.userAnswer
                }
              }
            }
          })
        }
        
        if (recordRes.data.totalTime) {
          const elapsed = recordRes.data.totalTime
          remainingTime.value = Math.max(0, examInfo.value.duration * 60 - elapsed)
        }
        
        startTimer()
      }
    }
  } catch (error) {
    console.error('获取考试数据失败:', error)
    ElMessage.error('获取考试数据失败')
  } finally {
    loading.value = false
  }
}

function startTimer() {
  if (timer.value) {
    clearInterval(timer.value)
  }
  
  timer.value = setInterval(() => {
    if (remainingTime.value > 0) {
      remainingTime.value--
      
      if (remainingTime.value === 300) {
        ElMessage.warning('距离考试结束还有5分钟！')
      }
      
      if (remainingTime.value === 60) {
        ElMessage.warning('距离考试结束还有1分钟！')
      }
    } else {
      clearInterval(timer.value)
      ElMessage.warning('考试时间到，正在自动提交试卷...')
      doSubmit()
    }
  }, 1000)
}

async function handleSubmit() {
  try {
    await ElMessageBox.confirm('确定要提交试卷吗？提交后将无法修改答案。', '提示', {
      type: 'warning',
      confirmButtonText: '确定提交',
      cancelButtonText: '继续答题'
    })
    
    await doSubmit()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('提交失败:', error)
    }
  }
}

async function doSubmit() {
  const answers = questions.value.map(q => {
    let userAnswer = ''
    if (q.questionType === 'MULTIPLE') {
      userAnswer = JSON.stringify(multiAnswersMap.value[q.id] || [])
    } else {
      userAnswer = answersMap.value[q.id] || ''
    }
    return {
      questionId: q.id,
      userAnswer
    }
  })
  
  try {
    await submitExam({
      recordId: recordId.value,
      answers
    })
    
    if (timer.value) {
      clearInterval(timer.value)
    }
    
    ElMessage.success('提交成功！')
    router.push('/exam/result')
  } catch (error) {
    console.error('提交试卷失败:', error)
    ElMessage.error(error.message || '提交失败')
  }
}

onMounted(() => {
  fetchExamData()
})

onUnmounted(() => {
  if (timer.value) {
    clearInterval(timer.value)
  }
})
</script>

<style lang="scss" scoped>
.exam-container {
  min-height: 100vh;
  background: #f0f2f5;
  padding-bottom: 200px;
}

.exam-header {
  position: sticky;
  top: 0;
  z-index: 100;
  background: #fff;
  padding: 15px 30px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.1);
  
  .exam-title {
    font-size: 20px;
    font-weight: bold;
    text-align: center;
    margin-bottom: 15px;
  }
  
  .exam-info {
    display: flex;
    justify-content: center;
    gap: 40px;
    align-items: center;
    
    .info-item {
      display: flex;
      align-items: center;
      
      .label {
        color: #999;
      }
      
      .value {
        color: #333;
        font-weight: bold;
      }
    }
    
    .timer-box {
      .timer {
        font-size: 24px;
        font-weight: bold;
        color: #409eff;
        
        &.timer-warning {
          color: #f56c6c;
          animation: pulse 1s infinite;
        }
      }
    }
  }
}

.exam-body {
  max-width: 900px;
  margin: 20px auto;
  padding: 0 20px;
}

.question-card {
  background: #fff;
  border-radius: 8px;
  margin-bottom: 20px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.08);
  
  .question-header {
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
    
    .question-score {
      margin-left: auto;
      color: #f56c6c;
      font-weight: bold;
    }
  }
  
  .question-content {
    padding: 20px;
    
    .question-text {
      font-size: 15px;
      line-height: 1.8;
      margin-bottom: 20px;
    }
    
    .options-group {
      .option-item {
        margin-bottom: 12px;
        
        &:last-child {
          margin-bottom: 0;
        }
        
        .option-label {
          font-weight: bold;
        }
      }
    }
    
    .fill-group {
      :deep(.el-textarea__inner) {
        font-size: 14px;
      }
    }
  }
}

.exam-footer {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  z-index: 100;
  background: #fff;
  box-shadow: 0 -2px 8px rgba(0,0,0,0.1);
  display: flex;
  align-items: center;
  padding: 15px 30px;
  
  .answer-card {
    flex: 1;
    
    .card-title {
      font-weight: bold;
      margin-bottom: 10px;
    }
    
    .card-content {
      display: flex;
      gap: 20px;
      
      .card-section {
        .section-title {
          font-size: 12px;
          color: #999;
          margin-bottom: 5px;
        }
        
        .section-items {
          display: flex;
          flex-wrap: wrap;
          gap: 5px;
          
          .answer-item {
            width: 28px;
            height: 28px;
            line-height: 28px;
            text-align: center;
            border: 1px solid #dcdfe6;
            border-radius: 4px;
            cursor: pointer;
            font-size: 12px;
            
            &.answered {
              background: #67c23a;
              color: #fff;
              border-color: #67c23a;
            }
            
            &.current {
              border-color: #409eff;
              color: #409eff;
              
              &.answered {
                background: #409eff;
                color: #fff;
              }
            }
          }
        }
      }
    }
  }
  
  .submit-area {
    display: flex;
    flex-direction: column;
    align-items: flex-end;
    gap: 10px;
    
    .submit-info {
      .answered-count {
        color: #67c23a;
        font-weight: bold;
      }
    }
  }
}

@keyframes pulse {
  0%, 100% {
    opacity: 1;
  }
  50% {
    opacity: 0.5;
  }
}
</style>
