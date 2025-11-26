package com.rbac.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.rbac.domain.PermissionDO;
import com.rbac.dto.PermissionDTO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 权限Mapper接口
 * 
 * @author System
 * @since 2024-01-01
 */
@Mapper
public interface PermissionMapper extends BaseMapper<PermissionDO> {

  /**
   * 根据角色ID查询权限列表
   */
  List<PermissionDTO> selectPermissionsByRoleId(@Param("roleId") Long roleId);

  /**
   * 根据用户ID查询权限列表
   */
  List<PermissionDTO> selectPermissionsByUserId(@Param("userId") Long userId);

  /**
   * 分页查询权限列表（带菜单信息）
   */
  Page<PermissionDTO> selectPermissionPageWithMenu(Page<PermissionDTO> page,
      @Param("permissionName") String permissionName,
      @Param("permissionCode") String permissionCode,
      @Param("menuId") Long menuId,
      @Param("operationType") String operationType,
      @Param("status") String status);

  /**
   * 根据菜单ID查询权限列表
   */
  List<PermissionDO> selectPermissionsByMenuId(@Param("menuId") Long menuId);

  /**
   * 根据权限代码查询权限
   */
  PermissionDO selectByPermissionCode(@Param("permissionCode") String permissionCode);

  /**
   * 删除角色权限关联
   */
  void deleteRolePermissions(@Param("roleId") Long roleId);

  /**
   * 批量插入角色权限关联
   */
  void insertRolePermissions(@Param("roleId") Long roleId, @Param("permissionIds") List<Long> permissionIds);
}
