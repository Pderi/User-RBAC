export interface Menu {
  id?: number
  parentId?: number | null
  menuName: string
  menuCode: string
  path: string
  icon?: string
  sortOrder: number
  status: 'active' | 'inactive'
  description?: string
  children?: Menu[]
  hasChildren?: boolean
  createdAt?: string
  updatedAt?: string
}

export interface MenuCreateRequest {
  parentId?: number | null
  menuName: string
  menuCode: string
  path: string
  icon?: string
  sortOrder: number
  status: 'active' | 'inactive'
  description?: string
}

export interface MenuUpdateRequest extends MenuCreateRequest {
  id: number
}

export type { PageParams, PageResult } from './common'