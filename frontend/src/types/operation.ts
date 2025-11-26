export interface Operation {
  id?: number
  operationName: string
  operationCode: string
  description?: string
  status: 'active' | 'inactive'
  createdAt?: string
  updatedAt?: string
}

export interface OperationCreateRequest {
  operationName: string
  operationCode: string
  description?: string
  status: 'active' | 'inactive'
}

export interface OperationUpdateRequest extends OperationCreateRequest {
  id: number
}

export type { PageParams, PageResult } from './common'
