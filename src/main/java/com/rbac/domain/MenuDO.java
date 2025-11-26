package com.rbac.domain;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 菜单数据对象
 * 用于数据库操作，包含所有数据库字段
 * 
 * @author System
 * @since 2024-01-01
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("menus")
public class MenuDO {

  /**
   * 主键ID
   */
  @TableId(value = "id", type = IdType.AUTO)
  private Long id;

  /**
   * 菜单名称
   */
  @TableField("menu_name")
  private String menuName;

  /**
   * 菜单代码
   */
  @TableField("menu_code")
  private String menuCode;

  /**
   * 父菜单ID
   */
  @TableField("parent_id")
  private Long parentId;

  /**
   * 菜单类型：menu-菜单，button-按钮
   */
  @TableField("menu_type")
  private String menuType;

  /**
   * 路由路径
   */
  @TableField("path")
  private String path;

  /**
   * 图标
   */
  @TableField("icon")
  private String icon;

  /**
   * 排序
   */
  @TableField("sort_order")
  private Integer sortOrder;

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
