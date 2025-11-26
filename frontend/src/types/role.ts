export interface Role {
  id?: number
  roleName: string
  roleCode: string
  description?: string
  status: 'active' | 'inactive'
  userCount?: number
  createdAt?: string
  updatedAt?: string
}

export interface RoleCreateRequest {
  roleName: string
  roleCode: string
  description?: string
  status: 'active' | 'inactive'
}

export interface RoleUpdateRequest extends RoleCreateRequest {
  id: number
}

export interface RolePageRequest {
  current: number
  size: number
  roleName?: string
  roleCode?: string
  status?: string
}

export interface RolePageResponse {
  records: Role[]
  total: number
  current: number
  size: number
}

// 权限相关类型
export interface Permission {
  id: number
  name: string
  code: string
  type: 'menu' | 'operation'
  parentId?: number
  children?: Permission[]
}

export interface RolePermission {
  menuId: number
  operationCode: string
  menuName: string
  operationName: string
}

export interface AssignPermissionRequest {
  menuIds: number[]
  operationCodes: string[]
}