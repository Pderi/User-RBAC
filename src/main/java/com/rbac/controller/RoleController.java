package com.rbac.controller;

import com.rbac.common.PageResult;
import com.rbac.common.Result;
import com.rbac.dto.RoleDTO;
import com.rbac.service.RoleService;
import com.rbac.util.BeanConverter;
import com.rbac.vo.RoleVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 角色管理控制
 * 
 * @author qjc
 * @since 2025-12
 */
@Slf4j
@RestController
@RequestMapping("/api/roles")
@RequiredArgsConstructor
@Validated
public class RoleController {

  private final RoleService roleService;

  /**
   * 分页查询角色列表
   */
  @PreAuthorize("hasAuthority('role_management:query')")
  @GetMapping("/page")
  public Result<PageResult<RoleVO>> getRolePage(
      @RequestParam(defaultValue = "1") Integer current,
      @RequestParam(defaultValue = "10") Integer size,
      @RequestParam(required = false) String roleName,
      @RequestParam(required = false) String roleCode,
      @RequestParam(required = false) String status) {

    PageResult<RoleDTO> result = roleService.getRolePage(current.longValue(), size.longValue(), roleName, roleCode,
        status);
    PageResult<RoleVO> voResult = PageResult.<RoleVO>builder()
        .records(BeanConverter.toRoleVOListFromDTO(result.getRecords()))
        .total(result.getTotal())
        .current(result.getCurrent())
        .size(result.getSize())
        .pages(result.getPages())
        .build();
    return Result.success(voResult);
  }

  /**
   * 获取所有角色（用于下拉选择
   */
  @PreAuthorize("hasAuthority('role_management:query')")
  @GetMapping("/all")
  public Result<List<RoleVO>> getAllRoles() {
    List<RoleDTO> roles = roleService.getAllRoles();
    return Result.success(BeanConverter.toRoleVOListFromDTO(roles));
  }

  /**
   * 根据ID查询角色详情
   */
  @PreAuthorize("hasAuthority('role_management:query')")
  @GetMapping("/{id}")
  public Result<RoleVO> getRoleById(@PathVariable Long id) {
    RoleDTO role = roleService.getRoleById(id);
    return Result.success(BeanConverter.toRoleVO(role));
  }

  /**
   * 创建角色
   */
  @PreAuthorize("hasAuthority('role_management:create')")
  @PostMapping
  public Result<Void> createRole(@Valid @RequestBody RoleDTO roleDTO) {
    roleService.createRole(roleDTO);
    return Result.success("角色创建成功");
  }

  /**
   * 更新角色
   */
  @PreAuthorize("hasAuthority('role_management:update')")
  @PutMapping("/{id}")
  public Result<Void> updateRole(@PathVariable Long id, @Valid @RequestBody RoleDTO roleDTO) {
    roleService.updateRole(id, roleDTO);
    return Result.success("角色更新成功");
  }

  /**
   * 删除角色
   */
  @PreAuthorize("hasAuthority('role_management:delete')")
  @DeleteMapping("/{id}")
  public Result<Void> deleteRole(@PathVariable Long id) {
    roleService.deleteRole(id);
    return Result.success("角色删除成功");
  }

  /**
   * 批量删除角色
   */
  @PreAuthorize("hasAuthority('role_management:delete')")
  @DeleteMapping("/batch")
  public Result<Void> batchDeleteRoles(@RequestBody Map<String, List<Long>> request) {
    List<Long> ids = request.get("ids");
    if (ids == null || ids.isEmpty()) {
      return Result.error("角色ID列表不能为空");
    }

    roleService.batchDeleteRoles(ids);
    return Result.success("批量删除成功");
  }

  /**
   * 分配角色权限
   */
  @PreAuthorize("hasAuthority('role_management:update')")
  @PutMapping("/{id}/permissions")
  public Result<Void> assignRolePermissions(
      @PathVariable Long id,
      @RequestBody Map<String, Object> request) {
    @SuppressWarnings("unchecked")
    List<Object> menuIdObjects = (List<Object>) request.get("menuIds");
    @SuppressWarnings("unchecked")
    List<String> operationCodes = (List<String>) request.get("operationCodes");

    if (menuIdObjects == null || operationCodes == null) {
      return Result.error("菜单ID和操作代码列表不能为");
    }

    // 统一将菜单ID转换Long，避Integer/Long 类型不匹
    List<Long> menuIds = new ArrayList<>();
    for (Object obj : menuIdObjects) {
      if (obj instanceof Number) {
        menuIds.add(((Number) obj).longValue());
      }
    }

    // 将菜单ID和操作代码组合成权限列表
    List<Map<String, Object>> permissions = new ArrayList<>();
    for (Long menuId : menuIds) {
      for (String operationCode : operationCodes) {
        Map<String, Object> permission = new HashMap<>();
        permission.put("menuId", menuId);
        permission.put("operationCode", operationCode);
        permissions.add(permission);
      }
    }

    roleService.assignRolePermissions(id, permissions);
    return Result.success("角色权限分配成功");
  }

  /**
   * 获取角色权限
   */
  @PreAuthorize("hasAuthority('role_management:query')")
  @GetMapping("/{id}/permissions")
  public Result<List<String>> getRolePermissions(@PathVariable Long id) {
    List<String> permissions = roleService.getRolePermissions(id);
    return Result.success(permissions);
  }
}
