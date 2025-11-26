import request from './request'
import type { LoginRequest, User } from '@/types/user'

// 用户登录
export const login = (data: LoginRequest) => {
  return request.post('/auth/login', data)
}

// 用户登出
export const logout = () => {
  return request.post('/auth/logout')
}

// 获取当前用户信息
export const getUserInfo = () => {
  return request.get('/auth/me')
}

// 修改密码
export const changePassword = (data: { oldPassword: string; newPassword: string }) => {
  return request.put('/auth/password', data)
}
