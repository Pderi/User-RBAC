package com.rbac.controller;

import com.rbac.common.PageResult;
import com.rbac.common.Result;
import com.rbac.domain.PermissionDO;
import com.rbac.dto.PermissionDTO;
import com.rbac.service.PermissionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

/**
 * 权限管理控制器（简化版）
 * 
 * @author System
 * @since 2024-01-01
 */
@Slf4j
@RestController
@RequestMapping("/api/permissions")
@RequiredArgsConstructor
@Validated
public class PermissionController {

  private final PermissionService permissionService;

  /**
   * 分页查询权限列表
   */
  @PreAuthorize("hasAuthority('permission_management:query')")
  @GetMapping("/page")
  public Result<PageResult<PermissionDTO>> getPermissionPage(
      @RequestParam(defaultValue = "1") Integer current,
      @RequestParam(defaultValue = "10") Integer size,
      @RequestParam(required = false) String permissionName,
      @RequestParam(required = false) String permissionCode,
      @RequestParam(required = false) Long menuId,
      @RequestParam(required = false) String operationType,
      @RequestParam(required = false) String status) {

    PageResult<PermissionDTO> result = permissionService.getPermissionPage(
        current.longValue(), size.longValue(),
        permissionName, permissionCode, menuId, operationType, status);
    return Result.success(result);
  }

  /**
   * 获取所有权限列表
   */
  @PreAuthorize("hasAuthority('permission_management:query')")
  @GetMapping("/all")
  public Result<List<PermissionDTO>> getAllPermissions() {
    List<PermissionDTO> permissions = permissionService.getAllPermissions();
    return Result.success(permissions);
  }

  /**
   * 根据ID查询权限详情
   */
  @PreAuthorize("hasAuthority('permission_management:query')")
  @GetMapping("/{id}")
  public Result<PermissionDTO> getPermissionById(@PathVariable Long id) {
    PermissionDO permission = permissionService.getById(id);
    if (permission == null) {
      return Result.error("权限不存在");
    }
    PermissionDTO dto = com.rbac.util.DOConverter.convertToPermissionDTO(permission);
    return Result.success(dto);
  }

  /**
   * 创建权限
   */
  @PreAuthorize("hasAuthority('permission_management:create')")
  @PostMapping
  public Result<Void> createPermission(@Valid @RequestBody PermissionDTO permissionDTO) {
    try {
      PermissionDO permission = com.rbac.util.DOConverter.convertToPermissionDO(permissionDTO);
      permissionService.save(permission);
      return Result.success("创建成功");
    } catch (Exception e) {
      log.error("创建权限失败", e);
      return Result.error("创建失败: " + e.getMessage());
    }
  }

  /**
   * 更新权限
   */
  @PreAuthorize("hasAuthority('permission_management:update')")
  @PutMapping("/{id}")
  public Result<Void> updatePermission(@PathVariable Long id, @Valid @RequestBody PermissionDTO permissionDTO) {
    try {
      PermissionDO existingPermission = permissionService.getById(id);
      if (existingPermission == null) {
        return Result.error("权限不存在");
      }

      permissionDTO.setId(id);
      PermissionDO permission = com.rbac.util.DOConverter.convertToPermissionDO(permissionDTO);
      permissionService.updateById(permission);
      return Result.success("更新成功");
    } catch (Exception e) {
      log.error("更新权限失败", e);
      return Result.error("更新失败: " + e.getMessage());
    }
  }

  /**
   * 删除权限
   */
  @PreAuthorize("hasAuthority('permission_management:delete')")
  @DeleteMapping("/{id}")
  public Result<Void> deletePermission(@PathVariable Long id) {
    try {
      PermissionDO permission = permissionService.getById(id);
      if (permission == null) {
        return Result.error("权限不存在");
      }

      permissionService.removeById(id);
      return Result.success("删除成功");
    } catch (Exception e) {
      log.error("删除权限失败", e);
      return Result.error("删除失败: " + e.getMessage());
    }
  }

  /**
   * 获取角色权限
   */
  @PreAuthorize("hasAuthority('permission_management:query')")
  @GetMapping("/roles/{roleId}")
  public Result<List<PermissionDTO>> getRolePermissions(@PathVariable Long roleId) {
    List<PermissionDTO> permissions = permissionService.getRolePermissions(roleId);
    return Result.success(permissions);
  }

  /**
   * 分配角色权限
   */
  @PreAuthorize("hasAuthority('permission_management:update')")
  @PutMapping("/role/{roleId}")
  public Result<Void> assignRolePermissions(@PathVariable Long roleId, @RequestBody List<Long> permissionIds) {
    try {
      permissionService.assignRolePermissions(roleId, permissionIds);
      return Result.success("分配成功");
    } catch (Exception e) {
      log.error("分配角色权限失败", e);
      return Result.error("分配失败: " + e.getMessage());
    }
  }

  /**
   * 获取用户权限
   */
  @PreAuthorize("hasAuthority('permission_management:query')")
  @GetMapping("/user/{userId}")
  public Result<List<PermissionDTO>> getUserPermissions(@PathVariable Long userId) {
    List<PermissionDTO> permissions = permissionService.getUserPermissions(userId);
    return Result.success(permissions);
  }

  /**
   * 根据菜单ID查询权限列表
   */
  @PreAuthorize("hasAuthority('permission_management:query')")
  @GetMapping("/menu/{menuId}")
  public Result<List<PermissionDTO>> getPermissionsByMenuId(@PathVariable Long menuId) {
    List<PermissionDTO> permissions = permissionService.getPermissionsByMenuId(menuId);
    return Result.success(permissions);
  }

  /**
   * 根据权限代码查询权限
   */
  @PreAuthorize("hasAuthority('permission_management:query')")
  @GetMapping("/code/{permissionCode}")
  public Result<PermissionDTO> getByPermissionCode(@PathVariable String permissionCode) {
    PermissionDTO permission = permissionService.getByPermissionCode(permissionCode);
    if (permission == null) {
      return Result.error("权限不存在");
    }
    return Result.success(permission);
  }
}