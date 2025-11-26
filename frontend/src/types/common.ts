// 通用分页查询参数
export interface PageParams {
  current: number
  size: number
}

// 通用分页响应
export interface PageResult<T> {
  records: T[]
  total: number
  current: number
  size: number
  pages?: number
}
