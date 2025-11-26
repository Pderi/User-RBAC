package com.rbac.controller;

import com.rbac.common.Result;
import com.rbac.dto.LoginRequest;
import com.rbac.dto.RoleDTO;
import com.rbac.dto.UserDTO;
import com.rbac.security.AuthenticatedUser;
import com.rbac.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.HashMap;
import java.util.Map;
import java.util.List;

/**
 * 认证控制器
 * 
 * @author System
 * @since 2024-01-01
 */
@Slf4j
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Validated
public class AuthController {

  private final UserService userService;

  /**
   * 用户登录
   */
  @PostMapping("/login")
  public Result<Map<String, Object>> login(@Valid @RequestBody LoginRequest request) {
    String token = userService.login(request.getUsername(), request.getPassword());

    Map<String, Object> data = new HashMap<>();
    data.put("token", token);
    data.put("username", request.getUsername());

    return Result.success("登录成功", data);
  }

  /**
   * 用户登出
   */
  @PostMapping("/logout")
  public Result<Void> logout() {
    // 这里可以实现登出逻辑，比如将token加入黑名单
    return Result.success("登出成功");
  }

  /**
   * 获取当前用户信息
   */
  @GetMapping("/me")
  public Result<Map<String, Object>> getCurrentUser() {
    Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
    if (authentication == null || !authentication.isAuthenticated()) {
      return Result.error(401, "未认证");
    }

    Object principal = authentication.getPrincipal();
    if (principal == null || "anonymousUser".equals(principal)) {
      return Result.error(401, "未认证");
    }

    UserDTO user;
    if (principal instanceof AuthenticatedUser) {
      AuthenticatedUser authUser = (AuthenticatedUser) principal;
      user = userService.getUserById(authUser.getId());
    } else {
      String username = authentication.getName();
      user = userService.getUserByUsername(username);
    }

    if (user == null) {
      return Result.error("用户不存在或已被禁用");
    }

    List<RoleDTO> roles = userService.getUserRoles(user.getId());
    List<String> permissions = userService.getUserPermissions(user.getId());

    Map<String, Object> data = new HashMap<>();
    data.put("id", user.getId());
    data.put("username", user.getUsername());
    data.put("email", user.getEmail());
    data.put("realName", user.getRealName());
    data.put("phone", user.getPhone());
    data.put("status", user.getStatus());
    data.put("roles", roles);
    data.put("permissions", permissions);

    return Result.success(data);
  }

  /**
   * 修改密码
   */
  @PutMapping("/password")
  public Result<Void> changePassword(@RequestBody Map<String, String> request) {
    String oldPassword = request.get("oldPassword");
    String newPassword = request.get("newPassword");

    if (oldPassword == null || newPassword == null) {
      return Result.error("参数不能为空");
    }

    // 这里应该从SecurityContext中获取当前用户ID
    Long userId = 1L;
    userService.changePassword(userId, oldPassword, newPassword);

    return Result.success("密码修改成功");
  }
}
