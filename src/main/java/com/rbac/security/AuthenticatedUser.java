package com.rbac.security;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 已认证用户信
 */
@Data
@AllArgsConstructor
public class AuthenticatedUser implements Serializable {

  private static final long serialVersionUID = 1L;

  /**
   * 用户ID
   */
  private Long id;

  /**
   * 用户
   */
  private String username;

  /**
   * 真实姓名
   */
  private String realName;

  /**
   * 邮箱
   */
  private String email;

  /**
   * 用户状
   */
  private String status;

  /**
   * 权限列表
   */
  private List<String> permissions;
}

