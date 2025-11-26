package com.rbac.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.rbac.common.PageResult;
import com.rbac.dto.MenuDTO;
import com.rbac.domain.MenuDO;

import java.util.List;

/**
 * 菜单服务接口
 * 
 * @author System
 * @since 2024-01-01
 */
public interface MenuService extends IService<MenuDO> {

  /**
   * 分页查询菜单列表
   */
  PageResult<MenuDTO> getMenuPage(Long current, Long size, String menuName, String menuCode, String status);

  /**
   * 获取菜单树
   */
  List<MenuDTO> getMenuTree();

  /**
   * 获取所有菜单（平铺结构）
   */
  List<MenuDTO> getAllMenus();

  /**
   * 根据ID查询菜单详情
   */
  MenuDTO getMenuById(Long id);

  /**
   * 创建菜单
   */
  void createMenu(MenuDTO menuDTO);

  /**
   * 更新菜单
   */
  void updateMenu(Long id, MenuDTO menuDTO);

  /**
   * 删除菜单
   */
  void deleteMenu(Long id);

  /**
   * 根据用户ID查询用户菜单
   */
  List<MenuDTO> getUserMenus(Long userId);

  /**
   * 根据角色ID查询角色菜单
   */
  List<MenuDTO> getRoleMenus(Long roleId);
}
