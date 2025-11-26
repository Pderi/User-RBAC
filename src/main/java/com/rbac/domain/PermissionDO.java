package com.rbac.domain;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 权限数据对象
 * 用于数据库操作，包含所有数据库字段
 * 
 * @author System
 * @since 2024-01-01
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("permissions")
public class PermissionDO {

  /**
   * 主键ID
   */
  @TableId(value = "id", type = IdType.AUTO)
  private Long id;

  /**
   * 权限名称
   */
  @TableField("permission_name")
  private String permissionName;

  /**
   * 权限代码
   */
  @TableField("permission_code")
  private String permissionCode;

  /**
   * 菜单ID
   */
  @TableField("menu_id")
  private Long menuId;

  /**
   * 操作类型：query-查询，create-创建，update-更新，delete-删除，export-导出，print-打印
   */
  @TableField("operation_type")
  private String operationType;

  /**
   * 权限描述
   */
  @TableField("description")
  private String description;

  /**
   * 状态：active-激活，inactive-禁用
   */
  @TableField("status")
  private String status;

  /**
   * 创建时间
   */
  @TableField(value = "created_at", fill = FieldFill.INSERT)
  private LocalDateTime createdAt;

  /**
   * 更新时间
   */
  @TableField(value = "updated_at", fill = FieldFill.INSERT_UPDATE)
  private LocalDateTime updatedAt;

  /**
   * 逻辑删除标志
   */
  @TableLogic
  @TableField("deleted")
  private Integer deleted;
}
