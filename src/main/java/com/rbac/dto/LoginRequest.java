package com.rbac.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * 登录请求DTO
 * 
 * @author qjc
 * @since 2025-12
 */
@Data
public class LoginRequest {

  /**
   * 用户
   */
  @NotBlank(message = "用户名不能为")
  private String username;

  /**
   * 密码
   */
  @NotBlank(message = "密码不能为空")
  private String password;
}
