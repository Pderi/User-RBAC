package com.rbac.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.rbac.common.PageResult;
import com.rbac.dto.RoleDTO;
import com.rbac.domain.RoleDO;

import java.util.List;
import java.util.Map;

/**
 * 角色服务接口
 * 
 * @author System
 * @since 2024-01-01
 */
public interface RoleService extends IService<RoleDO> {

  /**
   * 分页查询角色列表
   */
  PageResult<RoleDTO> getRolePage(Long current, Long size, String roleName, String roleCode, String status);

  /**
   * 获取所有角色（用于下拉选择）
   */
  List<RoleDTO> getAllRoles();

  /**
   * 根据ID查询角色详情
   */
  RoleDTO getRoleById(Long id);

  /**
   * 创建角色
   */
  void createRole(RoleDTO roleDTO);

  /**
   * 更新角色
   */
  void updateRole(Long id, RoleDTO roleDTO);

  /**
   * 删除角色
   */
  void deleteRole(Long id);

  /**
   * 批量删除角色
   */
  void batchDeleteRoles(List<Long> ids);

  /**
   * 分配角色权限
   */
  void assignRolePermissions(Long roleId, List<Map<String, Object>> permissions);

  /**
   * 获取角色权限
   */
  List<String> getRolePermissions(Long roleId);
}
