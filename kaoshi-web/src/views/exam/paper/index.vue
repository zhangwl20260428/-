<template>
  <div class="page-container">
    <div class="table-container">
      <h3 style="margin-bottom: 20px">可参加的考试</h3>
      <el-table :data="paperList" v-loading="loading" border stripe>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="paperName" label="试卷名称" min-width="250" />
        <el-table-column prop="totalScore" label="总分" width="100">
          <template #default="scope">
            <span class="score-text">{{ scope.row.totalScore }}分</span>
          </template>
        </el-table-column>
        <el-table-column prop="duration" label="时长" width="120">
          <template #default="scope">
            {{ scope.row.duration }}分钟
          </template>
        </el-table-column>
        <el-table-column prop="description" label="描述" min-width="200" show-overflow-tooltip />
        <el-table-column prop="createTime" label="创建时间" width="180" />
        <el-table-column label="状态" width="120">
          <template #default="scope">
            <el-tag :type="getExamStatus(scope.row).type">
              {{ getExamStatus(scope.row).text }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" fixed="right" width="150">
          <template #default="scope">
            <template v-if="!isExamTaken(scope.row)">
              <el-button type="primary" link size="small" @click="handleStartExam(scope.row)">
                开始考试
              </el-button>
            </template>
            <template v-else-if="isExamInProgress(scope.row)">
              <el-button type="warning" link size="small" @click="handleContinueExam(scope.row)">
                继续考试
              </el-button>
            </template>
            <template v-else>
              <el-button type="info" link size="small" @click="handleViewExam(scope.row)">
                查看记录
              </el-button>
            </template>
          </template>
        </el-table-column>
      </el-table>
      
      <el-pagination
        v-model:current-page="queryForm.current"
        v-model:page-size="queryForm.size"
        :page-sizes="[10, 20, 50]"
        :total="total"
        layout="total, sizes, prev, pager, next"
        class="pagination"
        @size-change="fetchData"
        @current-change="fetchData"
      />
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getPublishedPapers } from '@/api/paper'
import { getMyRecords, startExam } from '@/api/exam'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const userStore = useUserStore()

const loading = ref(false)
const total = ref(0)
const paperList = ref([])
const myRecords = ref([])

const queryForm = reactive({
  current: 1,
  size: 10
})

function isExamTaken(paper) {
  return myRecords.value.some(r => r.paperId === paper.id)
}

function isExamInProgress(paper) {
  const record = myRecords.value.find(r => r.paperId === paper.id)
  return record && record.status === 1
}

function getExamStatus(paper) {
  const record = myRecords.value.find(r => r.paperId === paper.id)
  if (!record) {
    return { text: '未参加', type: 'info' }
  }
  const statusMap = {
    0: { text: '未开始', type: 'info' },
    1: { text: '考试中', type: 'warning' },
    2: { text: '已提交', type: 'primary' },
    3: { text: '已批改', type: 'success' }
  }
  return statusMap[record.status] || { text: '未知', type: 'info' }
}

async function fetchData() {
  loading.value = true
  try {
    const [paperRes, recordRes] = await Promise.all([
      getPublishedPapers(),
      getMyRecords()
    ])
    
    if (paperRes.code === 200) {
      paperList.value = paperRes.data || []
      total.value = paperList.value.length
    }
    
    if (recordRes.code === 200) {
      myRecords.value = recordRes.data || []
    }
  } catch (error) {
    console.error('获取数据失败:', error)
  } finally {
    loading.value = false
  }
}

async function handleStartExam(paper) {
  try {
    await ElMessageBox.confirm(`确定要开始考试【${paper.paperName}】吗？`, '提示', {
      type: 'warning'
    })
    
    const res = await startExam(paper.id)
    if (res.code === 200) {
      router.push(`/exam/take/${res.data.id}`)
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('开始考试失败:', error)
      ElMessage.error(error.message || '开始考试失败')
    }
  }
}

function handleContinueExam(paper) {
  const record = myRecords.value.find(r => r.paperId === paper.id)
  if (record) {
    router.push(`/exam/take/${record.id}`)
  }
}

function handleViewExam(paper) {
  const record = myRecords.value.find(r => r.paperId === paper.id)
  if (record) {
    ElMessage.info('请前往考试结果页面查看详情')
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
</style>
