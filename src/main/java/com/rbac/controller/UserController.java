package com.rbac.controller;

import com.rbac.common.PageResult;
import com.rbac.common.Result;
import com.rbac.dto.UserDTO;
import com.rbac.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;
import java.util.Map;

/**
 * 用户管理控制器
 * 
 * @author System
 * @since 2024-01-01
 */
@Slf4j
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@Validated
public class UserController {

  private final UserService userService;

  /**
   * 分页查询用户列表
   */
  @PreAuthorize("hasAuthority('user_management:query')")
  @GetMapping
  public Result<PageResult<UserDTO>> getUserPage(
      @RequestParam(defaultValue = "1") Integer current,
      @RequestParam(defaultValue = "10") Integer size,
      @RequestParam(required = false) String username,
      @RequestParam(required = false) String realName,
      @RequestParam(required = false) String status) {

    PageResult<UserDTO> result = userService.getUserPage(current.longValue(), size.longValue(), username, realName,
        status);
    return Result.success(result);
  }

  /**
   * 根据ID查询用户详情
   */
  @PreAuthorize("hasAuthority('user_management:query')")
  @GetMapping("/{id}")
  public Result<UserDTO> getUserById(@PathVariable Long id) {
    UserDTO userDTO = userService.getUserById(id);
    return Result.success(userDTO);
  }

  /**
   * 创建用户
   */
  @PreAuthorize("hasAuthority('user_management:create')")
  @PostMapping
  public Result<Void> createUser(@Valid @RequestBody UserDTO userDTO) {
    userService.createUser(userDTO);
    return Result.success("用户创建成功");
  }

  /**
   * 更新用户
   */
  @PreAuthorize("hasAuthority('user_management:update')")
  @PutMapping("/{id}")
  public Result<Void> updateUser(@PathVariable Long id, @Valid @RequestBody UserDTO userDTO) {
    userService.updateUser(id, userDTO);
    return Result.success("用户更新成功");
  }

  /**
   * 删除用户
   */
  @PreAuthorize("hasAuthority('user_management:delete')")
  @DeleteMapping("/{id}")
  public Result<Void> deleteUser(@PathVariable Long id) {
    userService.deleteUser(id);
    return Result.success("用户删除成功");
  }

  /**
   * 重置用户密码
   */
  @PreAuthorize("hasAuthority('user_management:update')")
  @PutMapping("/{id}/reset-password")
  public Result<Void> resetPassword(@PathVariable Long id, @RequestBody Map<String, String> request) {
    String newPassword = request.get("newPassword");
    if (newPassword == null || newPassword.trim().isEmpty()) {
      return Result.error("新密码不能为空");
    }
    userService.resetPassword(id, newPassword);
    return Result.success("密码重置成功");
  }

  /**
   * 分配用户角色
   */
  @PreAuthorize("hasAuthority('user_management:update')")
  @PutMapping("/{id}/roles")
  public Result<Void> assignUserRoles(@PathVariable Long id, @RequestBody Map<String, List<Long>> request) {
    List<Long> roleIds = request.get("roleIds");
    if (roleIds == null) {
      return Result.error("角色ID列表不能为空");
    }
    userService.assignUserRoles(id, roleIds);
    return Result.success("角色分配成功");
  }

  /**
   * 获取用户角色
   */
  @PreAuthorize("hasAuthority('user_management:query')")
  @GetMapping("/{id}/roles")
  public Result<List<com.rbac.dto.RoleDTO>> getUserRoles(@PathVariable Long id) {
    List<com.rbac.dto.RoleDTO> roles = userService.getUserRoles(id);
    return Result.success(roles);
  }

  /**
   * 获取用户权限
   */
  @PreAuthorize("hasAuthority('user_management:query')")
  @GetMapping("/{id}/permissions")
  public Result<List<String>> getUserPermissions(@PathVariable Long id) {
    List<String> permissions = userService.getUserPermissions(id);
    return Result.success(permissions);
  }

  /**
   * 检查用户权限
   */
  @PreAuthorize("hasAuthority('user_management:query')")
  @PostMapping("/{id}/check-permission")
  public Result<Map<String, Object>> checkUserPermission(
      @PathVariable Long id,
      @RequestBody Map<String, String> request) {
    String menuCode = request.get("menuCode");
    String operationCode = request.get("operationCode");

    if (menuCode == null || operationCode == null) {
      return Result.error("菜单代码和操作代码不能为空");
    }

    boolean hasPermission = userService.hasPermission(id, menuCode, operationCode);

    Map<String, Object> data = Map.of(
        "hasPermission", hasPermission,
        "message", hasPermission ? "有权限" : "无此权限");

    return Result.success(data);
  }
}
