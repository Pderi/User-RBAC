package com.rbac.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.rbac.common.PageResult;
import com.rbac.domain.PermissionDO;
import com.rbac.dto.PermissionDTO;
import com.rbac.mapper.PermissionMapper;
import com.rbac.service.PermissionService;
import com.rbac.util.DOConverter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 权限服务实现类（简化版）
 * 
 * @author System
 * @since 2024-01-01
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PermissionServiceImpl extends ServiceImpl<PermissionMapper, PermissionDO> implements PermissionService {

  @Override
  public PageResult<PermissionDTO> getPermissionPage(Long current, Long size, String permissionName,
      String permissionCode, Long menuId, String operationType, String status) {
    Page<PermissionDTO> page = new Page<>(current, size);
    Page<PermissionDTO> result = baseMapper.selectPermissionPageWithMenu(page, permissionName, permissionCode,
        menuId, operationType, status);

    return PageResult.<PermissionDTO>builder()
        .records(result.getRecords())
        .total(result.getTotal())
        .current(result.getCurrent())
        .size(result.getSize())
        .build();
  }

  @Override
  public List<PermissionDTO> getAllPermissions() {
    LambdaQueryWrapper<PermissionDO> wrapper = new LambdaQueryWrapper<>();
    wrapper.eq(PermissionDO::getDeleted, 0)
        .orderByAsc(PermissionDO::getMenuId)
        .orderByAsc(PermissionDO::getOperationType);

    List<PermissionDO> permissions = list(wrapper);
    return permissions.stream()
        .map(DOConverter::convertToPermissionDTO)
        .collect(Collectors.toList());
  }

  @Override
  public List<PermissionDTO> getRolePermissions(Long roleId) {
    return baseMapper.selectPermissionsByRoleId(roleId);
  }

  @Override
  public List<PermissionDTO> getUserPermissions(Long userId) {
    return baseMapper.selectPermissionsByUserId(userId);
  }

  @Override
  @Transactional(rollbackFor = Exception.class)
  public void assignRolePermissions(Long roleId, List<Long> permissionIds) {
    // 先删除角色现有权限
    baseMapper.deleteRolePermissions(roleId);

    // 添加新权限
    if (permissionIds != null && !permissionIds.isEmpty()) {
      baseMapper.insertRolePermissions(roleId, permissionIds);
    }

    log.info("角色 {} 权限分配完成，权限数量: {}", roleId, permissionIds.size());
  }

  @Override
  public boolean hasPermission(Long userId, String permissionCode) {
    List<PermissionDTO> permissions = baseMapper.selectPermissionsByUserId(userId);
    return permissions.stream()
        .anyMatch(p -> permissionCode.equals(p.getPermissionCode()));
  }

  @Override
  public List<PermissionDTO> getPermissionsByMenuId(Long menuId) {
    List<PermissionDO> permissions = baseMapper.selectPermissionsByMenuId(menuId);
    return permissions.stream()
        .map(DOConverter::convertToPermissionDTO)
        .collect(Collectors.toList());
  }

  @Override
  public PermissionDTO getByPermissionCode(String permissionCode) {
    PermissionDO permission = baseMapper.selectByPermissionCode(permissionCode);
    return permission != null ? DOConverter.convertToPermissionDTO(permission) : null;
  }

}