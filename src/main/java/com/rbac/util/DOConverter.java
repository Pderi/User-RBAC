package com.rbac.util;

import com.rbac.domain.*;
import com.rbac.dto.*;
import org.springframework.beans.BeanUtils;

import java.util.List;
import java.util.stream.Collectors;

/**
 * DO和DTO转换工具类
 * 
 * @author System
 * @since 2024-01-01
 */
public class DOConverter {

  /**
   * UserDO转UserDTO
   */
  public static UserDTO toUserDTO(UserDO userDO) {
    if (userDO == null) {
      return null;
    }
    UserDTO userDTO = new UserDTO();
    BeanUtils.copyProperties(userDO, userDTO);
    userDTO.setCreateTime(userDO.getCreatedAt());
    userDTO.setUpdateTime(userDO.getUpdatedAt());
    // 将 roles 字段映射到 roleNames
    userDTO.setRoleNames(userDO.getRoles());
    return userDTO;
  }

  /**
   * UserDTO转UserDO
   */
  public static UserDO toUserDO(UserDTO userDTO) {
    if (userDTO == null) {
      return null;
    }
    UserDO userDO = new UserDO();
    BeanUtils.copyProperties(userDTO, userDO);
    userDO.setCreatedAt(userDTO.getCreateTime());
    userDO.setUpdatedAt(userDTO.getUpdateTime());
    return userDO;
  }

  /**
   * UserDO列表转UserDTO列表
   */
  public static List<UserDTO> toUserDTOList(List<UserDO> userDOList) {
    if (userDOList == null) {
      return null;
    }
    return userDOList.stream()
        .map(DOConverter::toUserDTO)
        .collect(Collectors.toList());
  }

  /**
   * RoleDO转RoleDTO
   */
  public static RoleDTO toRoleDTO(RoleDO roleDO) {
    if (roleDO == null) {
      return null;
    }
    RoleDTO roleDTO = new RoleDTO();
    BeanUtils.copyProperties(roleDO, roleDTO);
    roleDTO.setCreateTime(roleDO.getCreatedAt());
    roleDTO.setUpdateTime(roleDO.getUpdatedAt());
    return roleDTO;
  }

  /**
   * RoleDTO转RoleDO
   */
  public static RoleDO toRoleDO(RoleDTO roleDTO) {
    if (roleDTO == null) {
      return null;
    }
    RoleDO roleDO = new RoleDO();
    BeanUtils.copyProperties(roleDTO, roleDO);
    roleDO.setCreatedAt(roleDTO.getCreateTime());
    roleDO.setUpdatedAt(roleDTO.getUpdateTime());
    return roleDO;
  }

  /**
   * RoleDO列表转RoleDTO列表
   */
  public static List<RoleDTO> toRoleDTOList(List<RoleDO> roleDOList) {
    if (roleDOList == null) {
      return null;
    }
    return roleDOList.stream()
        .map(DOConverter::toRoleDTO)
        .collect(Collectors.toList());
  }

  /**
   * MenuDO转MenuDTO
   */
  public static MenuDTO toMenuDTO(MenuDO menuDO) {
    if (menuDO == null) {
      return null;
    }
    MenuDTO menuDTO = new MenuDTO();
    BeanUtils.copyProperties(menuDO, menuDTO);
    menuDTO.setCreateTime(menuDO.getCreatedAt());
    menuDTO.setUpdateTime(menuDO.getUpdatedAt());
    return menuDTO;
  }

  /**
   * MenuDTO转MenuDO
   */
  public static MenuDO toMenuDO(MenuDTO menuDTO) {
    if (menuDTO == null) {
      return null;
    }
    MenuDO menuDO = new MenuDO();
    BeanUtils.copyProperties(menuDTO, menuDO);
    menuDO.setCreatedAt(menuDTO.getCreateTime());
    menuDO.setUpdatedAt(menuDTO.getUpdateTime());
    return menuDO;
  }

  /**
   * MenuDO列表转MenuDTO列表
   */
  public static List<MenuDTO> toMenuDTOList(List<MenuDO> menuDOList) {
    if (menuDOList == null) {
      return null;
    }
    return menuDOList.stream()
        .map(DOConverter::toMenuDTO)
        .collect(Collectors.toList());
  }

  /**
   * PermissionDO转PermissionDTO（简化版）
   */
  public static PermissionDTO convertToPermissionDTO(PermissionDO permissionDO) {
    if (permissionDO == null) {
      return null;
    }
    PermissionDTO permissionDTO = new PermissionDTO();
    BeanUtils.copyProperties(permissionDO, permissionDTO);
    permissionDTO.setCreateTime(permissionDO.getCreatedAt());
    permissionDTO.setUpdateTime(permissionDO.getUpdatedAt());
    return permissionDTO;
  }

  /**
   * PermissionDTO转PermissionDO（简化版）
   */
  public static PermissionDO convertToPermissionDO(PermissionDTO permissionDTO) {
    if (permissionDTO == null) {
      return null;
    }
    PermissionDO permissionDO = new PermissionDO();
    BeanUtils.copyProperties(permissionDTO, permissionDO);
    permissionDO.setCreatedAt(permissionDTO.getCreateTime());
    permissionDO.setUpdatedAt(permissionDTO.getUpdateTime());
    return permissionDO;
  }

  /**
   * PermissionDO列表转PermissionDTO列表
   */
  public static List<PermissionDTO> toPermissionDTOList(List<PermissionDO> permissionDOList) {
    if (permissionDOList == null) {
      return null;
    }
    return permissionDOList.stream()
        .map(DOConverter::convertToPermissionDTO)
        .collect(Collectors.toList());
  }
}
