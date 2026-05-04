import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/stores/user'
import NProgress from 'nprogress'
import 'nprogress/nprogress.css'

NProgress.configure({ showSpinner: false })

const Layout = () => import('@/layouts/index.vue')

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/index.vue'),
    meta: { title: '登录' }
  },
  {
    path: '/',
    component: Layout,
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/dashboard/index.vue'),
        meta: { title: '首页', icon: 'HomeFilled' }
      },
      {
        path: 'system',
        name: 'System',
        meta: { title: '系统管理', icon: 'Setting' },
        children: [
          {
            path: 'user',
            name: 'UserManage',
            component: () => import('@/views/system/user/index.vue'),
            meta: { title: '用户管理', icon: 'User' }
          },
          {
            path: 'role',
            name: 'RoleManage',
            component: () => import('@/views/system/role/index.vue'),
            meta: { title: '角色管理', icon: 'UserFilled' }
          },
          {
            path: 'menu',
            name: 'MenuManage',
            component: () => import('@/views/system/menu/index.vue'),
            meta: { title: '菜单管理', icon: 'Menu' }
          }
        ]
      },
      {
        path: 'paper',
        name: 'Paper',
        meta: { title: '试卷管理', icon: 'Document' },
        children: [
          {
            path: 'manage',
            name: 'PaperManage',
            component: () => import('@/views/paper/manage/index.vue'),
            meta: { title: '试卷管理', icon: 'DocumentCopy' }
          },
          {
            path: 'question',
            name: 'QuestionManage',
            component: () => import('@/views/paper/question/index.vue'),
            meta: { title: '试题管理', icon: 'EditPen' }
          }
        ]
      },
      {
        path: 'exam',
        name: 'Exam',
        meta: { title: '考试管理', icon: 'DataLine' },
        children: [
          {
            path: 'paper',
            name: 'ExamPaper',
            component: () => import('@/views/exam/paper/index.vue'),
            meta: { title: '考试试卷', icon: 'Reading' }
          },
          {
            path: 'result',
            name: 'ExamResult',
            component: () => import('@/views/exam/result/index.vue'),
            meta: { title: '考试结果', icon: 'DataAnalysis' }
          }
        ]
      }
    ]
  },
  {
    path: '/exam/take/:recordId',
    name: 'TakeExam',
    component: () => import('@/views/exam/take/index.vue'),
    meta: { title: '在线考试' }
  },
  {
    path: '/exam/mark/:recordId',
    name: 'MarkExam',
    component: () => import('@/views/exam/mark/index.vue'),
    meta: { title: '批改试卷' }
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

const whiteList = ['/login']

router.beforeEach(async (to, from, next) => {
  NProgress.start()
  
  const userStore = useUserStore()
  const token = userStore.token
  
  if (token) {
    if (to.path === '/login') {
      next({ path: '/' })
    } else {
      if (userStore.userInfo) {
        next()
      } else {
        try {
          await userStore.getInfoAction()
          await userStore.getMenusAction()
          next({ ...to, replace: true })
        } catch (error) {
          await userStore.logoutAction()
          next({ path: '/login', query: { redirect: to.path } })
        }
      }
    }
  } else {
    if (whiteList.indexOf(to.path) !== -1) {
      next()
    } else {
      next({ path: '/login', query: { redirect: to.path } })
    }
  }
})

router.afterEach(() => {
  NProgress.done()
})

export default router
