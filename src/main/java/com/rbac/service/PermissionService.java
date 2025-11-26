package com.rbac.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.rbac.common.PageResult;
import com.rbac.dto.PermissionDTO;
import com.rbac.domain.PermissionDO;

import java.util.List;
import java.util.Map;

/**
 * 权限服务接口
 * 
 * @author System
 * @since 2024-01-01
 */
public interface PermissionService extends IService<PermissionDO> {

  /**
   * 分页查询权限列表
   */
  PageResult<PermissionDTO> getPermissionPage(Long current, Long size, String permissionName, String permissionCode,
      Long menuId, String operationType, String status);

  /**
   * 获取所有权限列表
   */
  List<PermissionDTO> getAllPermissions();

  /**
   * 获取角色权限
   */
  List<PermissionDTO> getRolePermissions(Long roleId);

  /**
   * 获取用户权限
   */
  List<PermissionDTO> getUserPermissions(Long userId);

  /**
   * 分配角色权限
   */
  void assignRolePermissions(Long roleId, List<Long> permissionIds);

  /**
   * 检查用户权限
   */
  boolean hasPermission(Long userId, String permissionCode);

  /**
   * 根据菜单ID查询权限列表
   */
  List<PermissionDTO> getPermissionsByMenuId(Long menuId);

  /**
   * 根据权限代码查询权限
   */
  PermissionDTO getByPermissionCode(String permissionCode);
}
