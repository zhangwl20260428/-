<template>
  <div class="page-container">
    <div class="page-header">
      <el-form :inline="true" :model="queryForm">
        <el-form-item label="状态">
          <el-select v-model="queryForm.status" placeholder="请选择状态" clearable>
            <el-option label="未开始" :value="0" />
            <el-option label="考试中" :value="1" />
            <el-option label="已提交" :value="2" />
            <el-option label="已批改" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleQuery">
            <el-icon><Search /></el-icon> 查询
          </el-button>
          <el-button @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
    </div>

    <div class="table-container">
      <el-table :data="tableData" v-loading="loading" border stripe>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="paperName" label="试卷名称" min-width="200" />
        <el-table-column prop="username" label="考生" width="120" />
        <el-table-column prop="totalScore" label="得分" width="100">
          <template #default="scope">
            <span :class="{'score-high': scope.row.totalScore >= scope.row.totalScoreSetting * 0.6, 'score-low': scope.row.totalScore < scope.row.totalScoreSetting * 0.6}">
              {{ scope.row.totalScore }}分
            </span>
            <span class="score-total">/{{ scope.row.totalScoreSetting }}分</span>
          </template>
        </el-table-column>
        <el-table-column prop="totalTime" label="用时" width="120">
          <template #default="scope">
            {{ formatTime(scope.row.totalTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="scope">
            <el-tag :type="getStatusTag(scope.row.status)">
              {{ getStatusText(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="考试时间" width="180">
          <template #default="scope">
            {{ scope.row.startTime || '-' }}
          </template>
        </el-table-column>
        <el-table-column label="操作" fixed="right" width="200">
          <template #default="scope">
            <el-button type="primary" link size="small" @click="handleView(scope.row)">
              详情
            </el-button>
            <el-button 
              v-if="scope.row.status === 2"
              type="warning" 
              link 
              size="small" 
              @click="handleMark(scope.row)"
            >
              批改
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <el-pagination
        v-model:current-page="queryForm.current"
        v-model:page-size="queryForm.size"
        :page-sizes="[10, 20, 50, 100]"
        :total="total"
        layout="total, sizes, prev, pager, next, jumper"
        class="pagination"
        @size-change="fetchData"
        @current-change="fetchData"
      />
    </div>

    <el-dialog v-model="viewDialogVisible" title="考试详情" width="900px">
      <el-descriptions :column="3" border>
        <el-descriptions-item label="试卷名称">{{ currentRecord.paperName }}</el-descriptions-item>
        <el-descriptions-item label="考生">{{ currentRecord.username }}</el-descriptions-item>
        <el-descriptions-item label="考试用时">{{ formatTime(currentRecord.totalTime) }}</el-descriptions-item>
        <el-descriptions-item label="总分">
          <span :class="{'score-high': currentRecord.totalScore >= currentRecord.totalScoreSetting * 0.6, 'score-low': currentRecord.totalScore < currentRecord.totalScoreSetting * 0.6}">
            {{ currentRecord.totalScore }}分
          </span>
          <span class="score-total">/{{ currentRecord.totalScoreSetting }}分</span>
        </el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="getStatusTag(currentRecord.status)">
            {{ getStatusText(currentRecord.status) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="考试时间">{{ currentRecord.startTime || '-' }}</el-descriptions-item>
      </el-descriptions>
      
      <el-divider content-position="left">答题详情</el-divider>
      
      <div class="answers-list">
        <div v-for="(answer, index) in currentAnswers" :key="answer.id" class="answer-card">
          <div class="answer-header">
            <span class="question-number">第{{ index + 1 }}题</span>
            <el-tag size="small" :type="getQuestionTypeTag(answer.question?.questionType)">
              {{ getQuestionTypeText(answer.question?.questionType) }}
            </el-tag>
            <span class="question-score">
              <template v-if="answer.isMarked">
                得分：<span :class="answer.isCorrect ? 'correct' : 'wrong'">{{ answer.score }}</span>分
              </template>
              <template v-else>
                待批改
              </template>
            </span>
          </div>
          <div class="answer-content">
            <p class="question-text">{{ answer.question?.questionText }}</p>
            <div v-if="answer.question?.options" class="options-list">
              <div v-for="(opt, optIndex) in parseOptions(answer.question.options)" :key="optIndex">
                <span class="option-label">{{ String.fromCharCode(65 + optIndex) }}.</span>
                <span>{{ opt.text }}</span>
                <el-tag v-if="opt.checked" type="success" size="small">正确答案</el-tag>
              </div>
            </div>
            <div class="answer-info">
              <div class="answer-item">
                <span class="label">考生答案：</span>
                <span class="value">{{ answer.userAnswer || '未作答' }}</span>
              </div>
              <div class="answer-item">
                <span class="label">正确答案：</span>
                <span class="value correct">{{ formatAnswer(answer) }}</span>
              </div>
            </div>
            <div v-if="answer.question?.analysis" class="analysis-section">
              <span class="analysis-label">题目解析：</span>
              <p class="analysis-text">{{ answer.question.analysis }}</p>
            </div>
          </div>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getExamResultList, getExamRecord } from '@/api/exam'

const router = useRouter()

const loading = ref(false)
const total = ref(0)
const tableData = ref([])
const viewDialogVisible = ref(false)
const currentRecord = ref({})
const currentAnswers = ref([])

const queryForm = reactive({
  current: 1,
  size: 10,
  status: null
})

function getStatusText(status) {
  const map = { 0: '未开始', 1: '考试中', 2: '已提交', 3: '已批改' }
  return map[status] || '未知'
}

function getStatusTag(status) {
  const map = { 0: 'info', 1: 'warning', 2: 'primary', 3: 'success' }
  return map[status] || 'info'
}

function getQuestionTypeText(type) {
  const map = { SINGLE: '单选题', MULTIPLE: '多选题', FILL: '填空题', JUDGE: '判断题' }
  return map[type] || '未知'
}

function getQuestionTypeTag(type) {
  const map = { SINGLE: 'primary', MULTIPLE: 'success', FILL: 'warning', JUDGE: 'info' }
  return map[type] || 'info'
}

function formatTime(seconds) {
  if (!seconds) return '-'
  const mins = Math.floor(seconds / 60)
  const secs = seconds % 60
  return `${mins}分${secs}秒`
}

function parseOptions(options) {
  try {
    return typeof options === 'string' ? JSON.parse(options) : options
  } catch (e) {
    return []
  }
}

function formatAnswer(answer) {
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
    const res = await getExamResultList(queryForm)
    if (res.code === 200) {
      tableData.value = res.data.records || []
      total.value = res.data.total || 0
    }
  } catch (error) {
    console.error('获取考试结果列表失败:', error)
  } finally {
    loading.value = false
  }
}

function handleQuery() {
  queryForm.current = 1
  fetchData()
}

function resetQuery() {
  queryForm.current = 1
  queryForm.status = null
  fetchData()
}

async function handleView(row) {
  currentRecord.value = row
  currentAnswers.value = []
  
  try {
    const res = await getExamRecord(row.id)
    if (res.code === 200 && res.data.answers) {
      currentAnswers.value = res.data.answers
    }
  } catch (error) {
    console.error('获取考试详情失败:', error)
  }
  
  viewDialogVisible.value = true
}

function handleMark(row) {
  router.push(`/exam/mark/${row.id}`)
}

onMounted(() => {
  fetchData()
})
</script>

<style lang="scss" scoped>
.score-high {
  color: #67c23a;
  font-weight: bold;
}

.score-low {
  color: #f56c6c;
  font-weight: bold;
}

.score-total {
  color: #999;
}

.answers-list {
  max-height: 500px;
  overflow-y: auto;
}

.answer-card {
  border: 1px solid #e4e7ed;
  border-radius: 4px;
  margin-bottom: 15px;
  
  .answer-header {
    display: flex;
    align-items: center;
    gap: 15px;
    padding: 10px 15px;
    background: #f5f7fa;
    border-bottom: 1px solid #e4e7ed;
    
    .question-number {
      font-weight: bold;
      color: #409eff;
    }
    
    .question-score {
      margin-left: auto;
      
      .correct {
        color: #67c23a;
        font-weight: bold;
      }
      
      .wrong {
        color: #f56c6c;
        font-weight: bold;
      }
    }
  }
  
  .answer-content {
    padding: 15px;
    
    .question-text {
      font-weight: bold;
      margin-bottom: 15px;
      line-height: 1.6;
    }
    
    .options-list {
      margin-bottom: 15px;
      
      > div {
        display: flex;
        align-items: flex-start;
        gap: 8px;
        margin-bottom: 8px;
        
        .option-label {
          font-weight: bold;
        }
      }
    }
    
    .answer-info {
      background: #f5f7fa;
      padding: 10px;
      border-radius: 4px;
      
      .answer-item {
        display: flex;
        align-items: flex-start;
        margin-bottom: 5px;
        
        &:last-child {
          margin-bottom: 0;
        }
        
        .label {
          color: #999;
          min-width: 80px;
        }
        
        .value {
          flex: 1;
          
          &.correct {
            color: #67c23a;
          }
        }
      }
    }
    
    .analysis-section {
      margin-top: 10px;
      padding-top: 10px;
      border-top: 1px dashed #e4e7ed;
      
      .analysis-label {
        color: #e6a23c;
        font-weight: bold;
      }
      
      .analysis-text {
        color: #666;
        margin-top: 5px;
        line-height: 1.6;
      }
    }
  }
}
</style>
