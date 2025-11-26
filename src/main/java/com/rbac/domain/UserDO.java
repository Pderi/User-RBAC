package com.rbac.domain;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 用户数据对象
 * 用于数据库操作，包含所有数据库字段
 * 
 * @author System
 * @since 2024-01-01
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("users")
public class UserDO {

  /**
   * 主键ID
   */
  @TableId(value = "id", type = IdType.AUTO)
  private Long id;

  /**
   * 用户名
   */
  @TableField("username")
  private String username;

  /**
   * 密码
   */
  @TableField("password")
  private String password;

  /**
   * 邮箱
   */
  @TableField("email")
  private String email;

  /**
   * 真实姓名
   */
  @TableField("real_name")
  private String realName;

  /**
   * 手机号
   */
  @TableField("phone")
  private String phone;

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
   * 角色名称列表（用于查询结果，非数据库字段）
   */
  @TableField(exist = false)
  private String roles;
}
