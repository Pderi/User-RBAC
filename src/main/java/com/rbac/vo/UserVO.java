package com.rbac.vo;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 用户视图对象
 * 
 * @author System
 * @since 2024-01-01
 */
@Data
public class UserVO {

  /**
   * 用户ID
   */
  private Long id;

  /**
   * 用户名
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
   * 手机号
   */
  private String phone;

  /**
   * 状态：active-激活，inactive-禁用
   */
  private String status;

  /**
   * 创建时间
   */
  private LocalDateTime createTime;

  /**
   * 更新时间
   */
  private LocalDateTime updateTime;

  /**
   * 用户角色列表
   */
  private List<RoleVO> roles;

  /**
   * 用户权限列表
   */
  private List<PermissionVO> permissions;
}
