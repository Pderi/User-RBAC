package com.rbac.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.rbac.domain.MenuDO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 菜单Mapper接口
 * 
 * @author System
 * @since 2024-01-01
 */
@Mapper
public interface MenuMapper extends BaseMapper<MenuDO> {

  /**
   * 查询菜单树
   */
  List<MenuDO> selectMenuTree();

  /**
   * 根据用户ID查询用户菜单
   */
  List<MenuDO> selectUserMenus(@Param("userId") Long userId);

  /**
   * 根据角色ID查询角色菜单
   */
  List<MenuDO> selectRoleMenus(@Param("roleId") Long roleId);

  /**
   * 检查菜单代码是否存在
   */
  int checkMenuCodeExists(@Param("menuCode") String menuCode, @Param("excludeId") Long excludeId);

  /**
   * 检查菜单是否有子菜单
   */
  int checkMenuHasChildren(@Param("menuId") Long menuId);

  /**
   * 检查菜单是否被角色使用
   */
  int checkMenuUsedByRoles(@Param("menuId") Long menuId);
}
