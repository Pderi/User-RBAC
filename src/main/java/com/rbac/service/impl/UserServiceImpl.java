package com.rbac.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.rbac.common.PageResult;
import com.rbac.dto.UserDTO;
import com.rbac.domain.UserDO;
import com.rbac.exception.BusinessException;
import com.rbac.mapper.UserMapper;
import com.rbac.service.UserService;
import com.rbac.util.DOConverter;
import com.rbac.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 用户服务实现类
 * 
 * @author System
 * @since 2024-01-01
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl extends ServiceImpl<UserMapper, UserDO> implements UserService {

  private final PasswordEncoder passwordEncoder;
  private final JwtUtil jwtUtil;

  @Override
  public String login(String username, String password) {
    log.info("用户登录尝试: username={}", username);

    // 查询用户
    UserDO userDO = this.getOne(new LambdaQueryWrapper<UserDO>()
        .eq(UserDO::getUsername, username)
        .eq(UserDO::getStatus, "active"));

    if (userDO == null) {
      log.warn("用户不存在: username={}", username);
      throw new BusinessException("用户名或密码错误");
    }

    if (!matchesPassword(password, userDO.getPassword())) {
      log.warn("密码验证失败: username={}", username);
      throw new BusinessException("用户名或密码错误");
    }

    // 如果数据库中存储的还是明文，登录成功后自动升级为加密密码
    if (!isPasswordEncoded(userDO.getPassword())) {
      userDO.setPassword(passwordEncoder.encode(password));
      this.updateById(userDO);
    }

    log.info("登录成功: username={}", username);
    return jwtUtil.generateToken(userDO.getId(), username);
  }

  @Override
  public PageResult<UserDTO> getUserPage(Long current, Long size, String username, String realName, String status) {
    Page<UserDO> page = new Page<>(current, size);
    Page<UserDO> result = baseMapper.selectUserPageWithRoles(page, username, realName, status);

    return new PageResult<>(
        DOConverter.toUserDTOList(result.getRecords()),
        result.getTotal(),
        result.getCurrent(),
        result.getSize());
  }

  @Override
  public UserDTO getUserById(Long id) {
    UserDO userDO = this.getById(id);
    if (userDO == null) {
      throw new BusinessException("用户不存在");
    }
    return DOConverter.toUserDTO(userDO);
  }

  @Override
  public UserDTO getUserByUsername(String username) {
    UserDO userDO = this.getOne(new LambdaQueryWrapper<UserDO>()
        .eq(UserDO::getUsername, username));
    if (userDO == null) {
      return null;
    }
    return DOConverter.toUserDTO(userDO);
  }

  @Override
  @Transactional(rollbackFor = Exception.class)
  public void createUser(UserDTO userDTO) {
    // 检查用户名是否已存在
    if (baseMapper.checkUsernameExists(userDTO.getUsername(), null) > 0) {
      throw new BusinessException("用户名已存在");
    }

    // 检查邮箱是否已存在（如果提供了邮箱）
    if (StrUtil.isNotBlank(userDTO.getEmail()) &&
        baseMapper.checkEmailExists(userDTO.getEmail(), null) > 0) {
      throw new BusinessException("邮箱已存在");
    }

    // 创建用户
    UserDO userDO = DOConverter.toUserDO(userDTO);
    userDO.setPassword(passwordEncoder.encode(userDTO.getPassword()));
    userDO.setStatus("active");

    this.save(userDO);

    // 分配角色
    if (userDTO.getRoleIds() != null && !userDTO.getRoleIds().isEmpty()) {
      // 这里应该调用角色分配服务
      log.info("为用户 {} 分配角色: {}", userDO.getId(), userDTO.getRoleIds());
    }
  }

  @Override
  @Transactional(rollbackFor = Exception.class)
  public void updateUser(Long id, UserDTO userDTO) {
    UserDO userDO = this.getById(id);
    if (userDO == null) {
      throw new BusinessException("用户不存在");
    }

    // 检查邮箱是否被其他用户使用
    if (StrUtil.isNotBlank(userDTO.getEmail()) &&
        baseMapper.checkEmailExists(userDTO.getEmail(), id) > 0) {
      throw new BusinessException("邮箱已被其他用户使用");
    }

    // 更新用户信息
    BeanUtil.copyProperties(userDTO, userDO, "password");
    this.updateById(userDO);

    // 更新角色
    if (userDTO.getRoleIds() != null) {
      // 这里应该调用角色分配服务
      log.info("更新用户 {} 的角色: {}", id, userDTO.getRoleIds());
    }
  }

  @Override
  @Transactional(rollbackFor = Exception.class)
  public void deleteUser(Long id) {
    UserDO userDO = this.getById(id);
    if (userDO == null) {
      throw new BusinessException("用户不存在");
    }

    // 不能删除自己
    // 这里需要从SecurityContext中获取当前用户ID
    // if (id.equals(getCurrentUserId())) {
    // throw new BusinessException("不能删除自己的账户");
    // }

    this.removeById(id);
  }

  @Override
  public void resetPassword(Long id, String newPassword) {
    UserDO userDO = this.getById(id);
    if (userDO == null) {
      throw new BusinessException("用户不存在");
    }

    userDO.setPassword(passwordEncoder.encode(newPassword));
    this.updateById(userDO);
  }

  @Override
  public void changePassword(Long userId, String oldPassword, String newPassword) {
    UserDO userDO = this.getById(userId);
    if (userDO == null) {
      throw new BusinessException("用户不存在");
    }

    if (!matchesPassword(oldPassword, userDO.getPassword())) {
      throw new BusinessException("原密码错误");
    }

    userDO.setPassword(passwordEncoder.encode(newPassword));
    this.updateById(userDO);
  }

  @Override
  @Transactional(rollbackFor = Exception.class)
  public void assignUserRoles(Long userId, List<Long> roleIds) {
    UserDO userDO = this.getById(userId);
    if (userDO == null) {
      throw new BusinessException("用户不存在");
    }

    // 先删除用户的所有角色
    baseMapper.deleteUserRoles(userId);

    // 为用户分配新角色
    for (Long roleId : roleIds) {
      baseMapper.insertUserRole(userId, roleId);
    }

    log.info("为用户 {} 分配角色成功: {}", userId, roleIds);
  }

  @Override
  public List<com.rbac.dto.RoleDTO> getUserRoles(Long userId) {
    List<com.rbac.domain.RoleDO> roles = baseMapper.selectUserRoles(userId);
    return roles.stream()
        .map(role -> {
          com.rbac.dto.RoleDTO dto = new com.rbac.dto.RoleDTO();
          dto.setId(role.getId());
          dto.setRoleName(role.getRoleName());
          dto.setRoleCode(role.getRoleCode());
          dto.setDescription(role.getDescription());
          dto.setStatus(role.getStatus());
          return dto;
        })
        .collect(Collectors.toList());
  }

  @Override
  public List<String> getUserPermissions(Long userId) {
    return baseMapper.selectUserPermissions(userId);
  }

  @Override
  public boolean hasPermission(Long userId, String menuCode, String operationCode) {
    List<String> permissions = getUserPermissions(userId);
    String permission = menuCode + ":" + operationCode;
    return permissions.contains(permission);
  }

  /**
   * 判断密码是否匹配
   */
  private boolean matchesPassword(String rawPassword, String storedPassword) {
    if (storedPassword == null) {
      return false;
    }
    if (isPasswordEncoded(storedPassword)) {
      return passwordEncoder.matches(rawPassword, storedPassword);
    }
    return rawPassword.equals(storedPassword);
  }

  /**
   * 判断密码是否已加密
   */
  private boolean isPasswordEncoded(String password) {
    return password != null && password.startsWith("$2a$");
  }
}
