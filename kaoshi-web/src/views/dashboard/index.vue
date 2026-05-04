<template>
  <div class="dashboard-container">
    <el-row :gutter="20" class="stats-row">
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-info">
              <div class="stat-value">{{ stats.paperCount }}</div>
              <div class="stat-label">试卷总数</div>
            </div>
            <div class="stat-icon icon-blue">
              <el-icon><Document /></el-icon>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-info">
              <div class="stat-value">{{ stats.questionCount }}</div>
              <div class="stat-label">试题总数</div>
            </div>
            <div class="stat-icon icon-green">
              <el-icon><EditPen /></el-icon>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-info">
              <div class="stat-value">{{ stats.userCount }}</div>
              <div class="stat-label">用户总数</div>
            </div>
            <div class="stat-icon icon-orange">
              <el-icon><User /></el-icon>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-info">
              <div class="stat-value">{{ stats.examCount }}</div>
              <div class="stat-label">考试次数</div>
            </div>
            <div class="stat-icon icon-purple">
              <el-icon><DataLine /></el-icon>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" class="content-row">
      <el-col :span="12">
        <el-card class="welcome-card">
          <template #header>
            <span>欢迎使用</span>
          </template>
          <div class="welcome-content">
            <h3>考试管理系统</h3>
            <p>当前用户：{{ userStore.userInfo?.nickname || userStore.userInfo?.username }}</p>
            <p>当前时间：{{ currentTime }}</p>
            <div class="quick-links">
              <el-button type="primary" @click="$router.push('/paper/manage')">
                <el-icon><Document /></el-icon> 试卷管理
              </el-button>
              <el-button type="success" @click="$router.push('/paper/question')">
                <el-icon><EditPen /></el-icon> 试题管理
              </el-button>
              <el-button type="warning" @click="$router.push('/exam/paper')">
                <el-icon><Reading /></el-icon> 考试中心
              </el-button>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card class="info-card">
          <template #header>
            <span>系统说明</span>
          </template>
          <div class="info-content">
            <ul>
              <li><strong>权限管理</strong>：用户管理、角色管理、菜单管理</li>
              <li><strong>试卷管理</strong>：试题管理（单选、多选、填空、判断）、试卷管理</li>
              <li><strong>考试管理</strong>：考试试卷、考试结果</li>
            </ul>
            <div class="version-info">
              <p>版本：v1.0.0</p>
              <p>技术栈：Vue 3 + Element Plus + Spring Boot 2.x + MyBatis-Plus</p>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useUserStore } from '@/stores/user'
import { getPaperList } from '@/api/paper'
import { getQuestionList } from '@/api/question'
import { getUserList } from '@/api/user'
import { getExamResultList } from '@/api/exam'
import dayjs from 'dayjs'

const userStore = useUserStore()

const stats = ref({
  paperCount: 0,
  questionCount: 0,
  userCount: 0,
  examCount: 0
})

const currentTime = ref('')
const timer = ref(null)

async function fetchStats() {
  try {
    const [paperRes, questionRes, userRes, examRes] = await Promise.all([
      getPaperList({ current: 1, size: 1 }),
      getQuestionList({ current: 1, size: 1 }),
      getUserList({ current: 1, size: 1 }),
      getExamResultList({ current: 1, size: 1 })
    ])
    
    stats.value.paperCount = paperRes.data?.total || 0
    stats.value.questionCount = questionRes.data?.total || 0
    stats.value.userCount = userRes.data?.total || 0
    stats.value.examCount = examRes.data?.total || 0
  } catch (error) {
    console.error('获取统计数据失败:', error)
  }
}

function updateTime() {
  currentTime.value = dayjs().format('YYYY-MM-DD HH:mm:ss')
}

onMounted(() => {
  fetchStats()
  updateTime()
  timer.value = setInterval(updateTime, 1000)
})

onUnmounted(() => {
  if (timer.value) {
    clearInterval(timer.value)
  }
})
</script>

<style lang="scss" scoped>
.dashboard-container {
  padding: 20px;
}

.stats-row {
  margin-bottom: 20px;
}

.stat-card {
  .stat-content {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }
  
  .stat-info {
    .stat-value {
      font-size: 32px;
      font-weight: bold;
      color: #333;
    }
    
    .stat-label {
      font-size: 14px;
      color: #999;
      margin-top: 5px;
    }
  }
  
  .stat-icon {
    width: 60px;
    height: 60px;
    border-radius: 8px;
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 30px;
    color: #fff;
    
    &.icon-blue {
      background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    }
    
    &.icon-green {
      background: linear-gradient(135deg, #11998e 0%, #38ef7d 100%);
    }
    
    &.icon-orange {
      background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
    }
    
    &.icon-purple {
      background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
    }
  }
}

.content-row {
  .welcome-card, .info-card {
    min-height: 250px;
  }
}

.welcome-content {
  h3 {
    font-size: 20px;
    margin-bottom: 15px;
    color: #409eff;
  }
  
  p {
    color: #666;
    margin-bottom: 10px;
  }
  
  .quick-links {
    margin-top: 20px;
    
    .el-button {
      margin-right: 10px;
    }
  }
}

.info-content {
  ul {
    list-style: none;
    padding: 0;
    
    li {
      padding: 10px 0;
      border-bottom: 1px solid #eee;
      color: #666;
      
      strong {
        color: #333;
      }
      
      &:last-child {
        border-bottom: none;
      }
    }
  }
  
  .version-info {
    margin-top: 20px;
    padding-top: 15px;
    border-top: 1px solid #eee;
    
    p {
      color: #999;
      font-size: 13px;
      margin-bottom: 5px;
    }
  }
}
</style>
