package com.rbac.vo;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 菜单视图对象
 * 
 * @author System
 * @since 2024-01-01
 */
@Data
public class MenuVO {

  /**
   * 菜单ID
   */
  private Long id;

  /**
   * 菜单名称
   */
  private String menuName;

  /**
   * 菜单代码
   */
  private String menuCode;

  /**
   * 菜单路径
   */
  private String menuPath;

  /**
   * 菜单图标
   */
  private String menuIcon;

  /**
   * 父菜单ID
   */
  private Long parentId;

  /**
   * 排序号
   */
  private Integer sortOrder;

  /**
   * 菜单类型：menu-菜单，button-按钮
   */
  private String menuType;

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
   * 子菜单列表
   */
  private List<MenuVO> children;
}
