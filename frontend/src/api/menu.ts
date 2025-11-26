import request from './request'
import type { Menu, MenuCreateRequest, MenuUpdateRequest } from '@/types/menu'
import type { PageParams, PageResult } from '@/types/common'

// 获取菜单树
export const getMenuTree = () => {
  return request.get('/menus')
}

// 获取所有菜单
export const getAllMenus = () => {
  return request.get('/menus/flat')
}

// 获取菜单列表（分页）
export const getMenuList = (params: PageParams & {
  menuName?: string
  menuCode?: string
  status?: string
}) => {
  return request.get<PageResult<Menu>>('/menus/page', { params })
}

// 获取菜单详情
export const getMenuById = (id: number) => {
  return request.get(`/menus/${id}`)
}

// 创建菜单
export const createMenu = (data: MenuCreateRequest) => {
  return request.post('/menus', data)
}

// 更新菜单
export const updateMenu = (id: number, data: MenuUpdateRequest) => {
  return request.put(`/menus/${id}`, data)
}

// 删除菜单
export const deleteMenu = (id: number) => {
  return request.delete(`/menus/${id}`)
}

// 获取用户菜单
export const getUserMenus = (userId: number) => {
  return request.get(`/menus/user/${userId}`)
}

// 获取角色菜单
export const getRoleMenus = (roleId: number) => {
  return request.get(`/menus/role/${roleId}`)
}
