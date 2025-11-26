package com.rbac.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 角色数据传输对象
 * 用于业务逻辑处理，不包含数据库相关注解
 * 
 * @author System
 * @since 2024-01-01
 */
@Data
public class RoleDTO {

  /**
   * 角色ID
   */
  private Long id;

  /**
   * 角色名称
   */
  @NotBlank(message = "角色名称不能为空")
  @Size(max = 50, message = "角色名称长度不能超过50位")
  private String roleName;

  /**
   * 角色代码
   */
  @NotBlank(message = "角色代码不能为空")
  @Size(max = 50, message = "角色代码长度不能超过50位")
  private String roleCode;

  /**
   * 角色描述
   */
  @Size(max = 200, message = "角色描述长度不能超过200位")
  private String description;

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
   * 权限ID列表
   */
  private List<Long> permissionIds;

  /**
   * 角色权限列表
   */
  private List<PermissionDTO> permissions;

  /**
   * 用户数量
   */
  private Long userCount;
}
