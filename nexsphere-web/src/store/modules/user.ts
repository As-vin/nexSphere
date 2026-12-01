import { defineStore } from 'pinia'
import { ref, computed } from 'vue'

const USER_INFO_KEY = 'nexsphere_userinfo'

/**
 * 用户信息接口
 */
export interface UserInfo {
  id: number
  username: string
  nickname: string
  avatar: string
  roles: string[]
}

function getStoredUserInfo(): UserInfo | null {
  try {
    const stored = localStorage.getItem(USER_INFO_KEY)
    if (stored) return JSON.parse(stored)
  } catch { /* empty */ }
  return null
}

/**
 * 用户状态管理
 * - Token 持久化到 localStorage
 * - 用户信息持久化到 localStorage
 * - 提供登录状态计算属性
 */
export const useUserStore = defineStore('user', () => {
  const token = ref<string>(localStorage.getItem('token') || '')
  const userInfo = ref<UserInfo | null>(getStoredUserInfo())

  const isLoggedIn = computed(() => !!token.value)

  function setToken(val: string) {
    token.value = val
    localStorage.setItem('token', val)
  }

  function setUserInfo(val: UserInfo) {
    userInfo.value = val
    localStorage.setItem(USER_INFO_KEY, JSON.stringify(val))
  }

  function logout() {
    token.value = ''
    userInfo.value = null
    localStorage.removeItem('token')
    localStorage.removeItem('nexsphere_login_time')
    localStorage.removeItem('nexsphere_strategy_active_categories')
    localStorage.removeItem('nexsphere_strategy_menu_force_visible')
    // 保留 USER_INFO_KEY，重新登录后可恢复头像和昵称
  }

  return {
    token,
    userInfo,
    isLoggedIn,
    setToken,
    setUserInfo,
    logout
  }
})
