import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { login, getInfo, logout } from '@/api/auth'
import { getMenus } from '@/api/menu'
import router from '@/router'

export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem('token') || '')
  const userInfo = ref(null)
  const permissions = ref([])
  const roles = ref([])
  const menus = ref([])

  const isLoggedIn = computed(() => !!token.value)

  function setToken(newToken) {
    token.value = newToken
    if (newToken) {
      localStorage.setItem('token', newToken)
    } else {
      localStorage.removeItem('token')
    }
  }

  async function loginAction(loginForm) {
    const res = await login(loginForm)
    if (res.code === 200) {
      setToken(res.data.token)
      userInfo.value = res.data.userInfo
      return true
    } else {
      throw new Error(res.message)
    }
  }

  async function getInfoAction() {
    try {
      const res = await getInfo()
      if (res.code === 200) {
        userInfo.value = res.data.userInfo
        permissions.value = res.data.permissions || []
        roles.value = res.data.roles || []
      }
      return res
    } catch (error) {
      throw error
    }
  }

  async function getMenusAction() {
    const res = await getMenus()
    if (res.code === 200) {
      menus.value = res.data || []
    }
    return res
  }

  async function logoutAction() {
    try {
      await logout()
    } catch (e) {
      console.log(e)
    }
    setToken('')
    userInfo.value = null
    permissions.value = []
    roles.value = []
    menus.value = []
    router.push('/login')
  }

  function resetToken() {
    setToken('')
  }

  return {
    token,
    userInfo,
    permissions,
    roles,
    menus,
    isLoggedIn,
    setToken,
    loginAction,
    getInfoAction,
    getMenusAction,
    logoutAction,
    resetToken
  }
})
