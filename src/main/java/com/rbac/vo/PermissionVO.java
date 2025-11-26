package com.rbac.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 权限视图对象
 * 
 * @author System
 * @since 2024-01-01
 */
@Data
public class PermissionVO {

  /**
   * 权限ID
   */
  private Long id;

  /**
   * 权限名称
   */
  private String permissionName;

  /**
   * 权限代码
   */
  private String permissionCode;

  /**
   * 权限描述
   */
  private String description;

  /**
   * 状态：active-激活，inactive-禁用
   */
  private String status;

  /**
   * 菜单ID
   */
  private Long menuId;

  /**
   * 菜单名称
   */
  private String menuName;

  /**
   * 菜单代码
   */
  private String menuCode;

  /**
   * 操作类型：query-查询，create-创建，update-更新，delete-删除，export-导出，print-打印
   */
  private String operationType;

  /**
   * 创建时间
   */
  private LocalDateTime createTime;

  /**
   * 更新时间
   */
  private LocalDateTime updateTime;
}
