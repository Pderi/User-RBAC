package com.rbac.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.rbac.domain.UserDO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 用户Mapper接口
 * 
 * @author System
 * @since 2024-01-01
 */
@Mapper
public interface UserMapper extends BaseMapper<UserDO> {

  /**
   * 分页查询用户列表（带角色信息）
   */
  Page<UserDO> selectUserPageWithRoles(Page<UserDO> page, @Param("username") String username,
      @Param("realName") String realName,
      @Param("status") String status);

  /**
   * 根据用户ID查询用户角色
   */
  List<Long> selectUserRoleIds(@Param("userId") Long userId);

  /**
   * 根据用户ID查询用户角色详情
   */
  List<com.rbac.domain.RoleDO> selectUserRoles(@Param("userId") Long userId);

  /**
   * 根据用户ID查询用户权限
   */
  List<String> selectUserPermissions(@Param("userId") Long userId);

  /**
   * 检查用户名是否存在
   */
  int checkUsernameExists(@Param("username") String username, @Param("excludeId") Long excludeId);

  /**
   * 检查邮箱是否存在
   */
  int checkEmailExists(@Param("email") String email, @Param("excludeId") Long excludeId);

  /**
   * 删除用户的所有角色
   */
  void deleteUserRoles(@Param("userId") Long userId);

  /**
   * 为用户分配角色
   */
  void insertUserRole(@Param("userId") Long userId, @Param("roleId") Long roleId);
}
