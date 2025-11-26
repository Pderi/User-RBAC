package com.rbac.vo;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 角色视图对象
 * 
 * @author System
 * @since 2024-01-01
 */
@Data
public class RoleVO {

  /**
   * 角色ID
   */
  private Long id;

  /**
   * 角色名称
   */
  private String roleName;

  /**
   * 角色代码
   */
  private String roleCode;

  /**
   * 角色描述
   */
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
   * 角色权限列表
   */
  private List<PermissionVO> permissions;

  /**
   * 用户数量
   */
  private Long userCount;
}
