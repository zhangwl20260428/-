<template>
  <div class="page-container">
    <div class="page-header">
      <el-form :inline="true" :model="queryForm">
        <el-form-item label="试卷名称">
          <el-input v-model="queryForm.paperName" placeholder="请输入试卷名称" clearable />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="queryForm.status" placeholder="请选择状态" clearable>
            <el-option label="未发布" :value="0" />
            <el-option label="已发布" :value="1" />
          </el-select>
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
        <el-table-column prop="paperName" label="试卷名称" min-width="200" />
        <el-table-column prop="totalScore" label="总分" width="100">
          <template #default="scope">
            <span class="score-text">{{ scope.row.totalScore }}分</span>
          </template>
        </el-table-column>
        <el-table-column prop="duration" label="时长" width="100">
          <template #default="scope">
            {{ scope.row.duration }}分钟
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="scope">
            <el-tag :type="scope.row.status === 1 ? 'success' : 'info'">
              {{ scope.row.status === 1 ? '已发布' : '未发布' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180" />
        <el-table-column label="操作" fixed="right" width="300">
          <template #default="scope">
            <el-button type="primary" link size="small" @click="handleView(scope.row)">
              查看
            </el-button>
            <el-button 
              type="warning" 
              link 
              size="small" 
              @click="handleEdit(scope.row)"
              :disabled="scope.row.status === 1"
            >
              编辑
            </el-button>
            <el-button 
              v-if="scope.row.status === 0"
              type="success" 
              link 
              size="small" 
              @click="handlePublish(scope.row)"
            >
              发布
            </el-button>
            <el-button 
              v-else
              type="info" 
              link 
              size="small" 
              @click="handleUnpublish(scope.row)"
            >
              取消发布
            </el-button>
            <el-button 
              type="danger" 
              link 
              size="small" 
              @click="handleDelete(scope.row)"
              :disabled="scope.row.status === 1"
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

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="1000px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="试卷名称" prop="paperName">
              <el-input v-model="form.paperName" placeholder="请输入试卷名称" />
            </el-form-item>
          </el-col>
          <el-col :span="6">
            <el-form-item label="试卷总分" prop="totalScore">
              <el-input-number v-model="form.totalScore" :min="1" :max="1000" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="6">
            <el-form-item label="考试时长(分钟)" prop="duration">
              <el-input-number v-model="form.duration" :min="1" :max="1000" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="试卷描述" prop="description">
          <el-input v-model="form.description" type="textarea" :rows="2" placeholder="请输入试卷描述（可选）" />
        </el-form-item>
      </el-form>

      <el-divider content-position="left">题目选择</el-divider>
      
      <div class="question-selection">
        <div class="selection-header">
          <span>已选题目：<span class="selected-count">{{ selectedQuestions.length }}</span> 道</span>
          <span>总分：<span :class="{'score-warning': calculateSelectedScore() !== form.totalScore}">{{ calculateSelectedScore() }}</span> 分</span>
          <el-button type="primary" size="small" @click="openQuestionDialog">
            <el-icon><Plus /></el-icon> 选择题目
          </el-button>
        </div>
        
        <el-table :data="selectedQuestions" border stripe size="small" max-height="300">
          <el-table-column type="index" label="序号" width="60" />
          <el-table-column prop="questionType" label="类型" width="100">
            <template #default="scope">
              <el-tag size="small" :type="getQuestionTypeTag(scope.row.questionType)">
                {{ getQuestionTypeText(scope.row.questionType) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="questionText" label="题目内容" min-width="200" show-overflow-tooltip />
          <el-table-column prop="questionScore" label="分值" width="80">
            <template #default="scope">
              <el-input-number 
                v-model="scope.row.questionScore" 
                :min="1" 
                :max="100"
                size="small"
                controls-position="right"
              />
            </template>
          </el-table-column>
          <el-table-column label="操作" width="80">
            <template #default="scope">
              <el-button type="danger" link size="small" @click="removeQuestion(scope.$index)">
                移除
              </el-button>
            </template>
          </el-table-column>
        </el-table>
        
        <el-alert 
          v-if="calculateSelectedScore() !== form.totalScore && selectedQuestions.length > 0"
          :title="`当前题目总分 ${calculateSelectedScore()} 分，与试卷设置总分 ${form.totalScore} 分不匹配`"
          type="warning"
          show-icon
          style="margin-top: 15px"
        />
      </div>

      <template #footer>
        <div class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="submitForm">确定</el-button>
        </div>
      </template>
    </el-dialog>

    <el-dialog v-model="questionDialogVisible" title="选择题目" width="900px">
      <div class="question-filter">
        <el-form :inline="true">
          <el-form-item label="题目类型">
            <el-select v-model="questionQuery.questionType" placeholder="请选择类型" clearable style="width: 150px">
              <el-option label="单选题" value="SINGLE" />
              <el-option label="多选题" value="MULTIPLE" />
              <el-option label="填空题" value="FILL" />
              <el-option label="判断题" value="JUDGE" />
            </el-select>
          </el-form-item>
          <el-form-item label="关键词">
            <el-input v-model="questionQuery.keyword" placeholder="请输入关键词" clearable style="width: 200px" />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="searchQuestions">查询</el-button>
          </el-form-item>
        </el-form>
      </div>
      
      <el-table 
        ref="questionTableRef"
        :data="availableQuestions" 
        border 
        stripe 
        max-height="400"
        @selection-change="handleQuestionSelectionChange"
      >
        <el-table-column type="selection" width="50" />
        <el-table-column prop="questionType" label="类型" width="100">
          <template #default="scope">
            <el-tag size="small" :type="getQuestionTypeTag(scope.row.questionType)">
              {{ getQuestionTypeText(scope.row.questionType) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="questionText" label="题目内容" min-width="300" show-overflow-tooltip />
        <el-table-column prop="score" label="默认分值" width="100">
          <template #default="scope">
            {{ scope.row.score }}分
          </template>
        </el-table-column>
      </el-table>
      
      <el-pagination
        v-model:current-page="questionQuery.current"
        v-model:page-size="questionQuery.size"
        :page-sizes="[10, 20, 50]"
        :total="questionTotal"
        layout="total, sizes, prev, pager, next"
        style="margin-top: 15px; text-align: right"
        @size-change="searchQuestions"
        @current-change="searchQuestions"
      />

      <template #footer>
        <div class="dialog-footer">
          <el-button @click="questionDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="confirmQuestionSelection">确定选择</el-button>
        </div>
      </template>
    </el-dialog>

    <el-dialog v-model="viewDialogVisible" title="试卷详情" width="900px">
      <el-descriptions :column="3" border>
        <el-descriptions-item label="试卷名称">{{ currentPaper.paperName }}</el-descriptions-item>
        <el-descriptions-item label="总分">{{ currentPaper.totalScore }}分</el-descriptions-item>
        <el-descriptions-item label="时长">{{ currentPaper.duration }}分钟</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="currentPaper.status === 1 ? 'success' : 'info'">
            {{ currentPaper.status === 1 ? '已发布' : '未发布' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ currentPaper.createTime }}</el-descriptions-item>
        <el-descriptions-item label="描述">{{ currentPaper.description || '-' }}</el-descriptions-item>
      </el-descriptions>
      
      <el-divider content-position="left">题目列表</el-divider>
      
      <el-table :data="currentPaperQuestions" border stripe max-height="400">
        <el-table-column type="index" label="序号" width="60" />
        <el-table-column prop="questionType" label="类型" width="100">
          <template #default="scope">
            <el-tag size="small" :type="getQuestionTypeTag(scope.row.questionType)">
              {{ getQuestionTypeText(scope.row.questionType) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="questionText" label="题目内容" min-width="300" show-overflow-tooltip />
        <el-table-column prop="score" label="分值" width="80">
          <template #default="scope">
            {{ scope.row.score }}分
          </template>
        </el-table-column>
      </el-table>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, nextTick } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getPaperList, addPaper, updatePaper, deletePaper, publishPaper, unpublishPaper, getPaper } from '@/api/paper'
import { getUnusedQuestions, getQuestionList, getQuestionsByPaper } from '@/api/question'

const loading = ref(false)
const total = ref(0)
const tableData = ref([])
const dialogVisible = ref(false)
const viewDialogVisible = ref(false)
const questionDialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref(null)
const questionTableRef = ref(null)
const selectedQuestions = ref([])
const availableQuestions = ref([])
const questionTotal = ref(0)
const tempSelectedQuestions = ref([])
const currentPaper = ref({})
const currentPaperQuestions = ref([])

const queryForm = reactive({
  current: 1,
  size: 10,
  paperName: '',
  status: null
})

const questionQuery = reactive({
  current: 1,
  size: 10,
  questionType: '',
  keyword: ''
})

const form = reactive({
  id: null,
  paperName: '',
  totalScore: 100,
  duration: 120,
  description: '',
  status: 0
})

const rules = {
  paperName: [{ required: true, message: '请输入试卷名称', trigger: 'blur' }],
  totalScore: [{ required: true, message: '请输入试卷总分', trigger: 'blur' }],
  duration: [{ required: true, message: '请输入考试时长', trigger: 'blur' }]
}

const dialogTitle = computed(() => isEdit.value ? '编辑试卷' : '新增试卷')

function getQuestionTypeText(type) {
  const map = { SINGLE: '单选题', MULTIPLE: '多选题', FILL: '填空题', JUDGE: '判断题' }
  return map[type] || '未知'
}

function getQuestionTypeTag(type) {
  const map = { SINGLE: 'primary', MULTIPLE: 'success', FILL: 'warning', JUDGE: 'info' }
  return map[type] || 'info'
}

function calculateSelectedScore() {
  return selectedQuestions.value.reduce((sum, q) => sum + (q.questionScore || 0), 0)
}

async function fetchData() {
  loading.value = true
  try {
    const res = await getPaperList(queryForm)
    if (res.code === 200) {
      tableData.value = res.data.records || []
      total.value = res.data.total || 0
    }
  } catch (error) {
    console.error('获取试卷列表失败:', error)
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
  queryForm.paperName = ''
  queryForm.status = null
  fetchData()
}

function handleAdd() {
  isEdit.value = false
  form.id = null
  form.paperName = ''
  form.totalScore = 100
  form.duration = 120
  form.description = ''
  selectedQuestions.value = []
  dialogVisible.value = true
}

async function handleEdit(row) {
  isEdit.value = true
  Object.assign(form, row)
  
  try {
    const res = await getPaper(row.id)
    if (res.code === 200 && res.data.questions) {
      selectedQuestions.value = res.data.questions.map((q, index) => ({
        ...q,
        questionScore: q.score || 0,
        sort: index + 1
      }))
    }
  } catch (error) {
    console.error('获取试卷详情失败:', error)
    selectedQuestions.value = []
  }
  
  dialogVisible.value = true
}

async function handleView(row) {
  currentPaper.value = row
  currentPaperQuestions.value = []
  
  try {
    const res = await getQuestionsByPaper(row.id)
    if (res.code === 200) {
      currentPaperQuestions.value = res.data || []
    }
  } catch (error) {
    console.error('获取试卷题目失败:', error)
  }
  
  viewDialogVisible.value = true
}

async function handlePublish(row) {
  try {
    await ElMessageBox.confirm('确定要发布该试卷吗？发布后将无法修改。', '提示', {
      type: 'warning'
    })
    await publishPaper(row.id)
    ElMessage.success('发布成功')
    fetchData()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('发布失败:', error)
      ElMessage.error(error.message || '发布失败')
    }
  }
}

async function handleUnpublish(row) {
  try {
    await ElMessageBox.confirm('确定要取消发布该试卷吗？', '提示', {
      type: 'warning'
    })
    await unpublishPaper(row.id)
    ElMessage.success('取消发布成功')
    fetchData()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('取消发布失败:', error)
    }
  }
}

async function handleDelete(row) {
  try {
    await ElMessageBox.confirm('确定要删除该试卷吗？', '提示', {
      type: 'warning'
    })
    await deletePaper(row.id)
    ElMessage.success('删除成功')
    fetchData()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除失败:', error)
    }
  }
}

function removeQuestion(index) {
  selectedQuestions.value.splice(index, 1)
}

async function openQuestionDialog() {
  tempSelectedQuestions.value = []
  await searchQuestions()
  questionDialogVisible.value = true
  
  await nextTick()
  if (questionTableRef.value) {
    questionTableRef.value.clearSelection()
    const selectedIds = selectedQuestions.value.map(q => q.id)
    availableQuestions.value.forEach(q => {
      if (selectedIds.includes(q.id)) {
        questionTableRef.value.toggleRowSelection(q, true)
      }
    })
  }
}

async function searchQuestions() {
  try {
    const res = await getQuestionList(questionQuery)
    if (res.code === 200) {
      availableQuestions.value = res.data.records || []
      questionTotal.value = res.data.total || 0
    }
  } catch (error) {
    console.error('搜索题目失败:', error)
  }
}

function handleQuestionSelectionChange(selection) {
  tempSelectedQuestions.value = selection
}

function confirmQuestionSelection() {
  const selectedIds = selectedQuestions.value.map(q => q.id)
  
  tempSelectedQuestions.value.forEach(q => {
    if (!selectedIds.includes(q.id)) {
      selectedQuestions.value.push({
        ...q,
        questionScore: q.score || 2,
        sort: selectedQuestions.value.length + 1
      })
    }
  })
  
  selectedQuestions.value = selectedQuestions.value.filter(q => 
    tempSelectedQuestions.value.some(tq => tq.id === q.id) || selectedIds.includes(q.id)
  )
  
  questionDialogVisible.value = false
}

async function submitForm() {
  if (!formRef.value) return
  
  try {
    await formRef.value.validate()
    
    if (selectedQuestions.value.length === 0) {
      ElMessage.error('请至少选择一道题目')
      return
    }
    
    const paperData = {
      ...form,
      paperQuestions: selectedQuestions.value.map((q, index) => ({
        questionId: q.id,
        questionScore: q.questionScore || q.score,
        sort: index + 1
      }))
    }
    
    if (isEdit.value) {
      await updatePaper(paperData)
      ElMessage.success('修改成功')
    } else {
      await addPaper(paperData)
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

onMounted(() => {
  fetchData()
})
</script>

<style lang="scss" scoped>
.score-text {
  color: #409eff;
  font-weight: bold;
}

.score-warning {
  color: #f56c6c;
  font-weight: bold;
}

.question-selection {
  .selection-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 15px;
    
    .selected-count {
      color: #409eff;
      font-weight: bold;
    }
  }
}

.question-filter {
  margin-bottom: 15px;
}
</style>
