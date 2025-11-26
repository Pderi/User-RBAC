package com.rbac.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.rbac.common.PageResult;
import com.rbac.domain.MenuDO;
import com.rbac.dto.MenuDTO;
import com.rbac.exception.BusinessException;
import com.rbac.mapper.MenuMapper;
import com.rbac.service.MenuService;
import com.rbac.util.DOConverter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 菜单服务实现类
 * 
 * @author System
 * @since 2024-01-01
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MenuServiceImpl extends ServiceImpl<MenuMapper, MenuDO> implements MenuService {

  @Override
  public PageResult<MenuDTO> getMenuPage(Long current, Long size, String menuName, String menuCode, String status) {
    Page<MenuDO> page = new Page<>(current, size);

    LambdaQueryWrapper<MenuDO> wrapper = new LambdaQueryWrapper<>();
    if (menuName != null && !menuName.trim().isEmpty()) {
      wrapper.like(MenuDO::getMenuName, menuName);
    }
    if (menuCode != null && !menuCode.trim().isEmpty()) {
      wrapper.like(MenuDO::getMenuCode, menuCode);
    }
    if (status != null && !status.trim().isEmpty()) {
      wrapper.eq(MenuDO::getStatus, status);
    }

    Page<MenuDO> result = this.page(page, wrapper);

    return PageResult.<MenuDTO>builder()
        .records(DOConverter.toMenuDTOList(result.getRecords()))
        .total(result.getTotal())
        .current(result.getCurrent())
        .size(result.getSize())
        .build();
  }

  @Override
  public List<MenuDTO> getMenuTree() {
    List<MenuDO> menuDOList = baseMapper.selectMenuTree();
    return DOConverter.toMenuDTOList(menuDOList);
  }

  @Override
  public List<MenuDTO> getAllMenus() {
    List<MenuDO> menuDOList = this.list();
    return DOConverter.toMenuDTOList(menuDOList);
  }

  @Override
  public MenuDTO getMenuById(Long id) {
    MenuDO menuDO = this.getById(id);
    if (menuDO == null) {
      throw new BusinessException("菜单不存在");
    }
    return DOConverter.toMenuDTO(menuDO);
  }

  @Override
  @Transactional(rollbackFor = Exception.class)
  public void createMenu(MenuDTO menuDTO) {
    // 检查菜单代码是否已存在
    if (baseMapper.checkMenuCodeExists(menuDTO.getMenuCode(), null) > 0) {
      throw new BusinessException("菜单代码已存在");
    }

    // 检查父菜单是否存在
    if (menuDTO.getParentId() != null && menuDTO.getParentId() > 0) {
      MenuDO parentMenuDO = this.getById(menuDTO.getParentId());
      if (parentMenuDO == null) {
        throw new BusinessException("父菜单不存在");
      }
    }

    MenuDO menuDO = DOConverter.toMenuDO(menuDTO);
    this.save(menuDO);
  }

  @Override
  @Transactional(rollbackFor = Exception.class)
  public void updateMenu(Long id, MenuDTO menuDTO) {
    MenuDO existingMenuDO = this.getById(id);
    if (existingMenuDO == null) {
      throw new BusinessException("菜单不存在");
    }

    // 检查菜单代码是否被其他菜单使用
    if (baseMapper.checkMenuCodeExists(menuDTO.getMenuCode(), id) > 0) {
      throw new BusinessException("菜单代码已被其他菜单使用");
    }

    // 检查父菜单是否存在且不能是自己
    if (menuDTO.getParentId() != null && menuDTO.getParentId() > 0) {
      if (menuDTO.getParentId().equals(id)) {
        throw new BusinessException("不能将自己设为父菜单");
      }
      MenuDO parentMenuDO = this.getById(menuDTO.getParentId());
      if (parentMenuDO == null) {
        throw new BusinessException("父菜单不存在");
      }
    }

    MenuDO menuDO = DOConverter.toMenuDO(menuDTO);
    menuDO.setId(id);
    this.updateById(menuDO);
  }

  @Override
  @Transactional(rollbackFor = Exception.class)
  public void deleteMenu(Long id) {
    MenuDO menuDO = this.getById(id);
    if (menuDO == null) {
      throw new BusinessException("菜单不存在");
    }

    // 检查是否有子菜单
    if (baseMapper.checkMenuHasChildren(id) > 0) {
      throw new BusinessException("该菜单下有子菜单，无法删除");
    }

    // 检查是否有角色使用此菜单
    if (baseMapper.checkMenuUsedByRoles(id) > 0) {
      throw new BusinessException("该菜单正在被角色使用，无法删除");
    }

    this.removeById(id);
  }

  @Override
  public List<MenuDTO> getUserMenus(Long userId) {
    List<MenuDO> menuDOList = baseMapper.selectUserMenus(userId);
    return DOConverter.toMenuDTOList(menuDOList);
  }

  @Override
  public List<MenuDTO> getRoleMenus(Long roleId) {
    List<MenuDO> menuDOList = baseMapper.selectRoleMenus(roleId);
    return DOConverter.toMenuDTOList(menuDOList);
  }
}