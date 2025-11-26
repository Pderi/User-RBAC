import request from './request'
import type { User, UserCreateRequest, UserUpdateRequest } from '@/types/user'
import type { PageParams, PageResult } from '@/types/common'

// 获取用户列表
export const getUserList = (params: PageParams) => {
  return request.get('/users', { params })
}

// 获取用户详情
export const getUserById = (id: number) => {
  return request.get(`/users/${id}`)
}

// 创建用户
export const createUser = (data: UserCreateRequest) => {
  return request.post('/users', data)
}

// 更新用户
export const updateUser = (id: number, data: UserUpdateRequest) => {
  return request.put(`/users/${id}`, data)
}

// 删除用户
export const deleteUser = (id: number) => {
  return request.delete(`/users/${id}`)
}

// 重置用户密码
export const resetUserPassword = (id: number, data: { newPassword: string }) => {
  return request.put(`/users/${id}/reset-password`, data)
}

// 分配用户角色
export const assignUserRoles = (id: number, roleIds: number[]) => {
  return request.put(`/users/${id}/roles`, { roleIds })
}

// 获取用户角色
export const getUserRoles = (id: number) => {
  return request.get(`/users/${id}/roles`)
}

// 获取用户权限
export const getUserPermissions = (id: number) => {
  return request.get(`/users/${id}/permissions`)
}

// 检查用户权限
export const checkUserPermission = (id: number, data: { menuCode: string; operationCode: string }) => {
  return request.post(`/users/${id}/check-permission`, data)
}
