package com.rbac.dto;

import lombok.Data;

import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 用户数据传输对象
 * 用于业务逻辑处理，不包含数据库相关注解
 * 
 * @author System
 * @since 2024-01-01
 */
@Data
public class UserDTO {

  /**
   * 用户ID
   */
  private Long id;

  /**
   * 用户名
   */
  @NotBlank(message = "用户名不能为空")
  @Size(min = 3, max = 50, message = "用户名长度必须在3-50位之间")
  private String username;

  /**
   * 密码
   */
  @NotBlank(message = "密码不能为空")
  @Size(min = 6, message = "密码至少6位")
  private String password;

  /**
   * 邮箱（可选）
   */
  @Email(message = "邮箱格式不正确")
  private String email;

  /**
   * 真实姓名
   */
  @NotBlank(message = "真实姓名不能为空")
  private String realName;

  /**
   * 手机号
   */
  @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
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
   * 角色ID列表
   */
  private List<Long> roleIds;

  /**
   * 用户角色列表
   */
  private List<RoleDTO> roles;

  /**
   * 用户权限列表
   */
  private List<PermissionDTO> permissions;

  /**
   * 角色名称字符串（用于显示）
   */
  private String roleNames;
}
