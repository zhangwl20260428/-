<template>
  <div class="page-container">
    <div class="page-header">
      <el-form :inline="true" :model="queryForm">
        <el-form-item label="题目类型">
          <el-select v-model="queryForm.questionType" placeholder="请选择类型" clearable>
            <el-option label="单选题" value="SINGLE" />
            <el-option label="多选题" value="MULTIPLE" />
            <el-option label="填空题" value="FILL" />
            <el-option label="判断题" value="JUDGE" />
          </el-select>
        </el-form-item>
        <el-form-item label="关键词">
          <el-input v-model="queryForm.keyword" placeholder="请输入关键词" clearable />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleQuery">
            <el-icon><Search /></el-icon> 查询
          </el-button>
          <el-button @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
      <div>
        <el-button type="primary" @click="handleAdd">
          <el-icon><Plus /></el-icon> 新增
        </el-button>
      </div>
    </div>

    <div class="table-container">
      <el-table :data="tableData" v-loading="loading" border stripe>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="questionType" label="类型" width="100">
          <template #default="scope">
            <el-tag :type="getQuestionTypeTag(scope.row.questionType)">
              {{ getQuestionTypeText(scope.row.questionType) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="questionText" label="题目内容" min-width="300" show-overflow-tooltip />
        <el-table-column prop="score" label="分值" width="80" />
        <el-table-column prop="isUsed" label="状态" width="100">
          <template #default="scope">
            <el-tag :type="scope.row.isUsed === 1 ? 'warning' : 'success'">
              {{ scope.row.isUsed === 1 ? '已使用' : '未使用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180" />
        <el-table-column label="操作" fixed="right" width="220">
          <template #default="scope">
            <el-button type="primary" link size="small" @click="handleView(scope.row)">
              查看
            </el-button>
            <el-button 
              type="warning" 
              link 
              size="small" 
              @click="handleEdit(scope.row)"
              :disabled="scope.row.isUsed === 1"
            >
              编辑
            </el-button>
            <el-button 
              type="danger" 
              link 
              size="small" 
              @click="handleDelete(scope.row)"
              :disabled="scope.row.isUsed === 1"
            >
              删除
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

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="800px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="题目类型" prop="questionType">
          <el-select v-model="form.questionType" placeholder="请选择题目类型" style="width: 100%">
            <el-option label="单选题" value="SINGLE" />
            <el-option label="多选题" value="MULTIPLE" />
            <el-option label="填空题" value="FILL" />
            <el-option label="判断题" value="JUDGE" />
          </el-select>
        </el-form-item>
        <el-form-item label="题目内容" prop="questionText">
          <el-input v-model="form.questionText" type="textarea" :rows="3" placeholder="请输入题目内容" />
        </el-form-item>
        
        <template v-if="form.questionType === 'SINGLE' || form.questionType === 'MULTIPLE'">
          <el-form-item label="选项设置">
            <div class="options-container">
              <div v-for="(opt, index) in options" :key="index" class="option-item">
                <span class="option-label">{{ String.fromCharCode(65 + index) }}.</span>
                <el-input v-model="options[index].text" placeholder="选项内容" style="flex: 1" />
                <el-checkbox v-model="options[index].checked" v-if="form.questionType === 'SINGLE'" :label="index">
                  正确
                </el-checkbox>
                <el-checkbox v-model="options[index].checked" v-else>
                  正确
                </el-checkbox>
                <el-button 
                  type="danger" 
                  link 
                  @click="removeOption(index)"
                  :disabled="options.length <= 2"
                >
                  <el-icon><Delete /></el-icon>
                </el-button>
              </div>
              <el-button type="primary" link @click="addOption" :disabled="options.length >= 10">
                <el-icon><Plus /></el-icon> 添加选项
              </el-button>
            </div>
          </el-form-item>
        </template>
        
        <template v-else-if="form.questionType === 'JUDGE'">
          <el-form-item label="正确答案" prop="answer">
            <el-radio-group v-model="form.answer">
              <el-radio value="true">正确</el-radio>
              <el-radio value="false">错误</el-radio>
            </el-radio-group>
          </el-form-item>
        </template>
        
        <template v-else-if="form.questionType === 'FILL'">
          <el-form-item label="正确答案" prop="answer">
            <el-input v-model="form.answer" type="textarea" :rows="2" placeholder="请输入正确答案（多个答案用换行分隔）" />
          </el-form-item>
        </template>
        
        <el-form-item label="题目解析" prop="analysis">
          <el-input v-model="form.analysis" type="textarea" :rows="2" placeholder="请输入题目解析（可选）" />
        </el-form-item>
        <el-form-item label="默认分值" prop="score">
          <el-input-number v-model="form.score" :min="1" :max="100" />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="submitForm">确定</el-button>
        </div>
      </template>
    </el-dialog>

    <el-dialog v-model="viewDialogVisible" title="题目详情" width="800px">
      <el-descriptions :column="1" border>
        <el-descriptions-item label="题目类型">
          <el-tag :type="getQuestionTypeTag(currentQuestion.questionType)">
            {{ getQuestionTypeText(currentQuestion.questionType) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="题目内容">
          <div class="question-text">{{ currentQuestion.questionText }}</div>
        </el-descriptions-item>
        <el-descriptions-item v-if="currentQuestion.options" label="选项">
          <div class="options-list">
            <div v-for="(opt, index) in parsedOptions" :key="index" class="option-item">
              <span class="option-label">{{ String.fromCharCode(65 + index) }}.</span>
              <span>{{ opt.text }}</span>
              <el-tag v-if="opt.checked" type="success">正确答案</el-tag>
            </div>
          </div>
        </el-descriptions-item>
        <el-descriptions-item label="正确答案">
          <div class="answer-text">{{ getAnswerDisplay(currentQuestion) }}</div>
        </el-descriptions-item>
        <el-descriptions-item v-if="currentQuestion.analysis" label="题目解析">
          <div class="analysis-text">{{ currentQuestion.analysis }}</div>
        </el-descriptions-item>
        <el-descriptions-item label="默认分值">
          {{ currentQuestion.score }}分
        </el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getQuestionList, addQuestion, updateQuestion, deleteQuestion } from '@/api/question'

const loading = ref(false)
const total = ref(0)
const tableData = ref([])
const dialogVisible = ref(false)
const viewDialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref(null)
const currentQuestion = ref({})
const options = ref([])

const queryForm = reactive({
  current: 1,
  size: 10,
  questionType: '',
  keyword: ''
})

const form = reactive({
  id: null,
  questionType: 'SINGLE',
  questionText: '',
  options: '',
  answer: '',
  analysis: '',
  score: 2
})

const rules = {
  questionType: [{ required: true, message: '请选择题目类型', trigger: 'change' }],
  questionText: [{ required: true, message: '请输入题目内容', trigger: 'blur' }],
  answer: [{ required: true, message: '请输入正确答案', trigger: 'blur' }]
}

const dialogTitle = computed(() => isEdit.value ? '编辑题目' : '新增题目')

const parsedOptions = computed(() => {
  try {
    if (currentQuestion.value.options) {
      return JSON.parse(currentQuestion.value.options)
    }
  } catch (e) {
    console.error(e)
  }
  return []
})

function getQuestionTypeText(type) {
  const map = { SINGLE: '单选题', MULTIPLE: '多选题', FILL: '填空题', JUDGE: '判断题' }
  return map[type] || '未知'
}

function getQuestionTypeTag(type) {
  const map = { SINGLE: 'primary', MULTIPLE: 'success', FILL: 'warning', JUDGE: 'info' }
  return map[type] || 'info'
}

function getAnswerDisplay(question) {
  if (question.questionType === 'JUDGE') {
    return question.answer === 'true' ? '正确' : '错误'
  }
  if (question.questionType === 'SINGLE' || question.questionType === 'MULTIPLE') {
    try {
      const opts = JSON.parse(question.options)
      const correct = opts.filter(o => o.checked).map((o, i) => String.fromCharCode(65 + opts.indexOf(o))).join('、')
      return correct || question.answer
    } catch (e) {
      return question.answer
    }
  }
  return question.answer
}

async function fetchData() {
  loading.value = true
  try {
    const res = await getQuestionList(queryForm)
    if (res.code === 200) {
      tableData.value = res.data.records || []
      total.value = res.data.total || 0
    }
  } catch (error) {
    console.error('获取题目列表失败:', error)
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
  queryForm.questionType = ''
  queryForm.keyword = ''
  fetchData()
}

function initOptions() {
  options.value = [
    { text: '', checked: false },
    { text: '', checked: false },
    { text: '', checked: false },
    { text: '', checked: false }
  ]
}

function handleAdd() {
  isEdit.value = false
  form.id = null
  form.questionType = 'SINGLE'
  form.questionText = ''
  form.options = ''
  form.answer = ''
  form.analysis = ''
  form.score = 2
  initOptions()
  dialogVisible.value = true
}

function handleView(row) {
  currentQuestion.value = { ...row }
  viewDialogVisible.value = true
}

function handleEdit(row) {
  isEdit.value = true
  Object.assign(form, row)
  
  if (row.questionType === 'SINGLE' || row.questionType === 'MULTIPLE') {
    try {
      options.value = row.options ? JSON.parse(row.options) : []
    } catch (e) {
      initOptions()
    }
  } else {
    initOptions()
  }
  
  dialogVisible.value = true
}

function addOption() {
  options.value.push({ text: '', checked: false })
}

function removeOption(index) {
  options.value.splice(index, 1)
}

function buildAnswer() {
  if (form.questionType === 'SINGLE') {
    const checkedIndex = options.value.findIndex(o => o.checked)
    if (checkedIndex >= 0) {
      form.answer = String.fromCharCode(65 + checkedIndex)
    }
    form.options = JSON.stringify(options.value)
  } else if (form.questionType === 'MULTIPLE') {
    const checkedIndices = options.value
      .map((o, i) => o.checked ? String.fromCharCode(65 + i) : null)
      .filter(Boolean)
    form.answer = JSON.stringify(checkedIndices)
    form.options = JSON.stringify(options.value)
  }
}

async function submitForm() {
  if (!formRef.value) return
  try {
    if (form.questionType === 'SINGLE' || form.questionType === 'MULTIPLE') {
      if (options.value.every(o => !o.text)) {
        ElMessage.error('请至少填写一个选项')
        return
      }
      if (options.value.every(o => !o.checked)) {
        ElMessage.error('请选择正确答案')
        return
      }
      buildAnswer()
    }
    
    await formRef.value.validate()
    
    if (isEdit.value) {
      await updateQuestion(form)
      ElMessage.success('修改成功')
    } else {
      await addQuestion(form)
      ElMessage.success('新增成功')
    }
    
    dialogVisible.value = false
    fetchData()
  } catch (error) {
    console.error('提交失败:', error)
    if (error.message) {
      ElMessage.error(error.message)
    }
  }
}

async function handleDelete(row) {
  try {
    await ElMessageBox.confirm('确定要删除该题目吗？', '提示', {
      type: 'warning'
    })
    await deleteQuestion(row.id)
    ElMessage.success('删除成功')
    fetchData()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除失败:', error)
    }
  }
}

onMounted(() => {
  fetchData()
})
</script>

<style lang="scss" scoped>
.options-container {
  width: 100%;
  
  .option-item {
    display: flex;
    align-items: center;
    gap: 10px;
    margin-bottom: 10px;
    
    .option-label {
      width: 30px;
      font-weight: bold;
    }
  }
}

.question-text, .analysis-text, .answer-text {
  white-space: pre-wrap;
  line-height: 1.6;
}

.options-list {
  .option-item {
    display: flex;
    align-items: center;
    gap: 10px;
    margin-bottom: 8px;
    
    .option-label {
      font-weight: bold;
    }
  }
}
</style>
