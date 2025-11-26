import request from './request'
import type { Role, RoleCreateRequest, RoleUpdateRequest } from '@/types/role'
import type { PageParams, PageResult } from '@/types/common'

// 角色管理API
export const roleApi = {
  // 分页查询角色列表
  getRolePage: (params: PageParams & {
    roleName?: string
    roleCode?: string
    status?: string
  }) => {
    return request.get<PageResult<Role>>('/roles/page', { params })
  },

  // 获取所有角色
  getAllRoles: () => {
    return request.get<Role[]>('/roles/all')
  },

  // 获取角色详情
  getRoleById: (id: number) => {
    return request.get<Role>(`/roles/${id}`)
  },

  // 创建角色
  createRole: (data: RoleCreateRequest) => {
    return request.post('/roles', data)
  },

  // 更新角色
  updateRole: (id: number, data: RoleUpdateRequest) => {
    return request.put(`/roles/${id}`, data)
  },

  // 删除角色
  deleteRole: (id: number) => {
    return request.delete(`/roles/${id}`)
  },

  // 批量删除角色
  batchDeleteRoles: (ids: number[]) => {
    return request.delete('/roles/batch', { data: { ids } })
  },

  // 分配角色权限
  assignRolePermissions: (id: number, data: { menuIds: number[]; operationCodes: string[] }) => {
    return request.put(`/roles/${id}/permissions`, data)
  },

  // 获取角色权限
  getRolePermissions: (id: number) => {
    return request.get(`/roles/${id}/permissions`)
  }
}

// 获取角色列表（简化版本）
export const getRoleList = (params: PageParams) => {
  return roleApi.getRolePage(params)
}

// 导出默认对象
export default roleApi
