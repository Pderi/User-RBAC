package com.rbac.domain;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 角色数据对象
 * 用于数据库操作，包含所有数据库字段
 * 
 * @author System
 * @since 2024-01-01
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("roles")
public class RoleDO {

  /**
   * 主键ID
   */
  @TableId(value = "id", type = IdType.AUTO)
  private Long id;

  /**
   * 角色名称
   */
  @TableField("role_name")
  private String roleName;

  /**
   * 角色代码
   */
  @TableField("role_code")
  private String roleCode;

  /**
   * 角色描述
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

  /**
   * 用户数量（用于查询结果，非数据库字段）
   */
  @TableField(exist = false)
  private Long userCount;
}
