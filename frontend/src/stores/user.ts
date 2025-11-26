import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { login, getUserInfo } from '@/api/auth'
import type { User, LoginRequest } from '@/types/user'

export const useUserStore = defineStore('user', () => {
  // 状态
  const token = ref<string>(localStorage.getItem('token') || '')
  const user = ref<User | null>(null)
  const permissions = ref<string[]>([])

  // 计算属性
  const isLoggedIn = computed(() => !!token.value)
  const userInfo = computed(() => user.value)

  // 登录
  const loginUser = async (loginData: LoginRequest) => {
    try {
      const response = await login(loginData)
      token.value = response.data.token
      localStorage.setItem('token', token.value)

      // 获取用户信息
      await fetchUserInfo()

      return response
    } catch (error) {
      throw error
    }
  }

  // 获取用户信息
  const fetchUserInfo = async () => {
    try {
      const response = await getUserInfo()
      user.value = response.data
      permissions.value = response.data.permissions || []
    } catch (error) {
      console.error('获取用户信息失败:', error)
    }
  }

  // 初始化用户信息
  const initUser = async () => {
    if (token.value) {
      try {
        await fetchUserInfo()
      } catch (error) {
        // 如果获取用户信息失败，清除token
        logout()
      }
    }
  }

  // 登出
  const logout = () => {
    token.value = ''
    user.value = null
    permissions.value = []
    localStorage.removeItem('token')
  }

  // 检查权限
  const hasPermission = (permission: string) => {
    if (!permission) return true
    return permissions.value.includes(permission)
  }

  // 检查多个权限（需要全部拥有）
  const hasAllPermissions = (permissionList: string[]) => {
    return permissionList.every(permission => hasPermission(permission))
  }

  // 检查多个权限（拥有任意一个即可）
  const hasAnyPermission = (permissionList: string[]) => {
    return permissionList.some(permission => hasPermission(permission))
  }

  return {
    // 状态
    token,
    user,
    permissions,
    // 计算属性
    isLoggedIn,
    userInfo,
    // 方法
    loginUser,
    fetchUserInfo,
    initUser,
    logout,
    hasPermission,
    hasAllPermissions,
    hasAnyPermission
  }
})
