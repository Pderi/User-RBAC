package com.rbac.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.rbac.common.PageResult;
import com.rbac.domain.RoleDO;
import com.rbac.dto.RoleDTO;
import com.rbac.exception.BusinessException;
import com.rbac.mapper.RoleMapper;
import com.rbac.service.RoleService;
import com.rbac.util.DOConverter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

/**
 * 角色服务实现类
 * 
 * @author System
 * @since 2024-01-01
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RoleServiceImpl extends ServiceImpl<RoleMapper, RoleDO> implements RoleService {

  @Override
  public PageResult<RoleDTO> getRolePage(Long current, Long size, String roleName, String roleCode, String status) {
    Page<RoleDO> page = new Page<>(current, size);
    Page<RoleDO> result = baseMapper.selectRolePage(page, roleName, roleCode, status);

    return new PageResult<>(
        DOConverter.toRoleDTOList(result.getRecords()),
        result.getTotal(),
        result.getCurrent(),
        result.getSize());
  }

  @Override
  public List<RoleDTO> getAllRoles() {
    List<RoleDO> roleDOList = this.list(new LambdaQueryWrapper<RoleDO>()
        .eq(RoleDO::getStatus, "active")
        .orderByAsc(RoleDO::getRoleName));
    return DOConverter.toRoleDTOList(roleDOList);
  }

  @Override
  public RoleDTO getRoleById(Long id) {
    RoleDO roleDO = this.getById(id);
    if (roleDO == null) {
      throw new BusinessException("角色不存在");
    }
    return DOConverter.toRoleDTO(roleDO);
  }

  @Override
  @Transactional(rollbackFor = Exception.class)
  public void createRole(RoleDTO roleDTO) {
    // 检查角色代码是否已存在
    if (baseMapper.checkRoleCodeExists(roleDTO.getRoleCode(), null) > 0) {
      throw new BusinessException("角色代码已存在");
    }

    RoleDO roleDO = DOConverter.toRoleDO(roleDTO);
    roleDO.setStatus("active");
    this.save(roleDO);

    // 分配权限
    if (roleDTO.getPermissionIds() != null && !roleDTO.getPermissionIds().isEmpty()) {
      // 这里应该调用权限分配服务
      log.info("为角色 {} 分配权限: {}", roleDO.getId(), roleDTO.getPermissionIds());
    }
  }

  @Override
  @Transactional(rollbackFor = Exception.class)
  public void updateRole(Long id, RoleDTO roleDTO) {
    RoleDO roleDO = this.getById(id);
    if (roleDO == null) {
      throw new BusinessException("角色不存在");
    }

    // 检查角色代码是否被其他角色使用
    if (StrUtil.isNotBlank(roleDTO.getRoleCode()) &&
        baseMapper.checkRoleCodeExists(roleDTO.getRoleCode(), id) > 0) {
      throw new BusinessException("角色代码已被其他角色使用");
    }

    // 更新角色信息
    BeanUtil.copyProperties(roleDTO, roleDO, "id");
    this.updateById(roleDO);

    // 更新权限
    if (roleDTO.getPermissionIds() != null) {
      // 这里应该调用权限分配服务
      log.info("更新角色 {} 的权限: {}", id, roleDTO.getPermissionIds());
    }
  }

  @Override
  @Transactional(rollbackFor = Exception.class)
  public void deleteRole(Long id) {
    RoleDO roleDO = this.getById(id);
    if (roleDO == null) {
      throw new BusinessException("角色不存在");
    }

    // 检查角色是否被用户使用
    if (baseMapper.checkRoleUsedByUsers(id) > 0) {
      throw new BusinessException("该角色正在被用户使用，无法删除");
    }

    this.removeById(id);
  }

  @Override
  @Transactional(rollbackFor = Exception.class)
  public void batchDeleteRoles(List<Long> ids) {
    if (ids == null || ids.isEmpty()) {
      throw new BusinessException("角色ID列表不能为空");
    }

    // 检查每个角色是否被用户使用
    for (Long id : ids) {
      if (baseMapper.checkRoleUsedByUsers(id) > 0) {
        RoleDO roleDO = this.getById(id);
        String roleName = roleDO != null ? roleDO.getRoleName() : "未知角色";
        throw new BusinessException("角色 \"" + roleName + "\" 正在被用户使用，无法删除");
      }
    }

    // 批量删除角色
    this.removeByIds(ids);
    log.info("批量删除角色成功: {}", ids);
  }

  @Override
  @Transactional(rollbackFor = Exception.class)
  public void assignRolePermissions(Long roleId, List<Map<String, Object>> permissions) {
    RoleDO roleDO = this.getById(roleId);
    if (roleDO == null) {
      throw new BusinessException("角色不存在");
    }

    // 先删除角色的所有权限
    baseMapper.deleteRolePermissions(roleId);

    // 为角色分配新权限
    for (Map<String, Object> permission : permissions) {
      Long menuId = (Long) permission.get("menuId");
      String operationCode = (String) permission.get("operationCode");
      if (menuId != null && operationCode != null) {
        baseMapper.insertRolePermission(roleId, menuId, operationCode);
      }
    }

    log.info("为角色 {} 分配权限成功: {}", roleId, permissions);
  }

  @Override
  public List<String> getRolePermissions(Long roleId) {
    return baseMapper.selectRolePermissions(roleId);
  }
}