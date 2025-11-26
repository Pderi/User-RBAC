package com.rbac.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.rbac.common.PageResult;
import com.rbac.dto.UserDTO;
import com.rbac.domain.UserDO;

import java.util.List;

/**
 * 用户服务接口
 * 
 * @author System
 * @since 2024-01-01
 */
public interface UserService extends IService<UserDO> {

  /**
   * 用户登录
   */
  String login(String username, String password);

  /**
   * 分页查询用户列表
   */
  PageResult<UserDTO> getUserPage(Long current, Long size, String username, String realName, String status);

  /**
   * 根据ID查询用户详情
   */
  UserDTO getUserById(Long id);

  /**
   * 根据用户名查询用户
   */
  UserDTO getUserByUsername(String username);

  /**
   * 创建用户
   */
  void createUser(UserDTO userDTO);

  /**
   * 更新用户
   */
  void updateUser(Long id, UserDTO userDTO);

  /**
   * 删除用户
   */
  void deleteUser(Long id);

  /**
   * 重置用户密码
   */
  void resetPassword(Long id, String newPassword);

  /**
   * 修改密码
   */
  void changePassword(Long userId, String oldPassword, String newPassword);

  /**
   * 分配用户角色
   */
  void assignUserRoles(Long userId, List<Long> roleIds);

  /**
   * 获取用户角色
   */
  List<com.rbac.dto.RoleDTO> getUserRoles(Long userId);

  /**
   * 获取用户权限
   */
  List<String> getUserPermissions(Long userId);

  /**
   * 检查用户权限
   */
  boolean hasPermission(Long userId, String menuCode, String operationCode);
}
