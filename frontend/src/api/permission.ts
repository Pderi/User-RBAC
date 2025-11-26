import request from './request'
import type { Permission, PermissionCreateRequest, PermissionUpdateRequest } from '@/types/permission'
import type { PageParams, PageResult } from '@/types/common'

// 获取权限列表
export const getPermissionList = (params: PageParams & {
  permissionName?: string
  permissionCode?: string
  menuId?: number
  operationType?: string
  status?: string
}) => {
  return request.get<PageResult<Permission>>('/permissions/page', { params })
}

// 获取所有权限
export const getAllPermissions = () => {
  return request.get('/permissions/all')
}

// 获取权限详情
export const getPermissionById = (id: number) => {
  return request.get(`/permissions/${id}`)
}

// 创建权限
export const createPermission = (data: PermissionCreateRequest) => {
  return request.post('/permissions', data)
}

// 更新权限
export const updatePermission = (id: number, data: PermissionUpdateRequest) => {
  return request.put(`/permissions/${id}`, data)
}

// 删除权限
export const deletePermission = (id: number) => {
  return request.delete(`/permissions/${id}`)
}

// 获取角色权限
export const getRolePermissions = (roleId: number) => {
  return request.get(`/permissions/roles/${roleId}`)
}

// 分配角色权限
export const assignRolePermissions = (roleId: number, permissionIds: number[]) => {
  return request.put(`/permissions/role/${roleId}`, permissionIds)
}

// 获取用户权限
export const getUserPermissions = (userId: number) => {
  return request.get(`/permissions/user/${userId}`)
}

// 根据菜单ID获取权限
export const getPermissionsByMenuId = (menuId: number) => {
  return request.get(`/permissions/menu/${menuId}`)
}

// 根据权限代码获取权限
export const getPermissionByCode = (permissionCode: string) => {
  return request.get(`/permissions/code/${permissionCode}`)
}