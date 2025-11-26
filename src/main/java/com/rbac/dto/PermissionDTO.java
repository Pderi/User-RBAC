package com.rbac.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.time.LocalDateTime;

/**
 * 权限数据传输对象
 * 用于业务逻辑处理，不包含数据库相关注解
 * 
 * @author System
 * @since 2024-01-01
 */
@Data
public class PermissionDTO {

  /**
   * 权限ID
   */
  private Long id;

  /**
   * 权限名称
   */
  @NotBlank(message = "权限名称不能为空")
  @Size(max = 50, message = "权限名称长度不能超过50位")
  private String permissionName;

  /**
   * 权限代码
   */
  @NotBlank(message = "权限代码不能为空")
  @Size(max = 50, message = "权限代码长度不能超过50位")
  private String permissionCode;

  /**
   * 菜单ID
   */
  @NotNull(message = "菜单ID不能为空")
  private Long menuId;

  /**
   * 操作类型：query-查询，create-创建，update-更新，delete-删除，export-导出，print-打印
   */
  @NotBlank(message = "操作类型不能为空")
  private String operationType;

  /**
   * 菜单名称（用于显示）
   */
  private String menuName;

  /**
   * 权限描述
   */
  @Size(max = 200, message = "权限描述长度不能超过200位")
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
}
