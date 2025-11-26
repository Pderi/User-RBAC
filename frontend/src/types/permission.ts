export interface Permission {
  id?: number
  permissionName: string
  permissionCode: string
  menuId: number
  menuName?: string
  operationType: 'query' | 'create' | 'update' | 'delete' | 'export' | 'print'
  description?: string
  status: 'active' | 'inactive'
  createdAt?: string
  updatedAt?: string
}

export interface PermissionCreateRequest {
  permissionName: string
  permissionCode: string
  menuId: number
  operationType: 'query' | 'create' | 'update' | 'delete' | 'export' | 'print'
  description?: string
  status: 'active' | 'inactive'
}

export interface PermissionUpdateRequest extends PermissionCreateRequest {
  id: number
}

export type { PageParams, PageResult } from './common'
