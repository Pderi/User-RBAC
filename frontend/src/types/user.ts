// 用户类型定义
export interface User {
  id: number
  username: string
  email?: string
  realName: string
  phone?: string
  status: string
  roles?: Role[]
  permissions?: string[]
}

// 角色类型定义
export interface Role {
  id: number
  roleName: string
  roleCode: string
  description?: string
  status: string
}

// 登录请求
export interface LoginRequest {
  username: string
  password: string
}

// 用户创建请求
export interface UserCreateRequest {
  username: string
  password: string
  email?: string
  realName: string
  phone?: string
  roleIds?: number[]
}

// 用户更新请求
export interface UserUpdateRequest {
  email?: string
  realName?: string
  phone?: string
  status?: string
  roleIds?: number[]
}

export type { PageParams, PageResult } from './common'
