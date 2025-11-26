package com.rbac.util;

import com.rbac.dto.RoleDTO;
import com.rbac.vo.RoleVO;
import org.springframework.beans.BeanUtils;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Bean转换工具类
 * 
 * @author System
 * @since 2024-01-01
 */
public class BeanConverter {

  /**
   * RoleDTO转RoleVO
   */
  public static RoleVO toRoleVO(RoleDTO roleDTO) {
    if (roleDTO == null) {
      return null;
    }
    RoleVO vo = new RoleVO();
    BeanUtils.copyProperties(roleDTO, vo);
    return vo;
  }

  /**
   * RoleDTO列表转RoleVO列表
   */
  public static List<RoleVO> toRoleVOListFromDTO(List<RoleDTO> roleDTOs) {
    if (roleDTOs == null) {
      return null;
    }
    return roleDTOs.stream()
        .map(BeanConverter::toRoleVO)
        .collect(Collectors.toList());
  }

}
