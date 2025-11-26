package com.rbac.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 菜单数据传输对象
 * 用于业务逻辑处理，不包含数据库相关注解
 * 
 * @author System
 * @since 2024-01-01
 */
@Data
public class MenuDTO {

  /**
   * 菜单ID
   */
  private Long id;

  /**
   * 菜单名称
   */
  @NotBlank(message = "菜单名称不能为空")
  @Size(max = 50, message = "菜单名称长度不能超过50位")
  private String menuName;

  /**
   * 菜单代码
   */
  @NotBlank(message = "菜单代码不能为空")
  @Size(max = 50, message = "菜单代码长度不能超过50位")
  private String menuCode;

  /**
   * 父菜单ID
   */
  private Long parentId;

  /**
   * 菜单类型：menu-菜单，button-按钮
   */
  private String menuType;

  /**
   * 路由路径
   */
  @Size(max = 200, message = "路由路径长度不能超过200位")
  private String path;

  /**
   * 图标
   */
  @Size(max = 50, message = "图标长度不能超过50位")
  private String icon;

  /**
   * 排序
   */
  private Integer sortOrder;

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
  private List<MenuDTO> children;


}
