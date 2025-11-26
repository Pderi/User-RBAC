package com.rbac.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.rbac.domain.RoleDO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 角色Mapper接口
 * 
 * @author System
 * @since 2024-01-01
 */
@Mapper
public interface RoleMapper extends BaseMapper<RoleDO> {

    /**
     * 分页查询角色列表
     */
    Page<RoleDO> selectRolePage(Page<RoleDO> page, @Param("roleName") String roleName,
            @Param("roleCode") String roleCode,
            @Param("status") String status);

    /**
     * 根据角色ID查询角色权限
     */
    List<String> selectRolePermissions(@Param("roleId") Long roleId);

    /**
     * 检查角色代码是否存在
     */
    int checkRoleCodeExists(@Param("roleCode") String roleCode, @Param("excludeId") Long excludeId);

    /**
     * 检查角色是否被用户使用
     */
    int checkRoleUsedByUsers(@Param("roleId") Long roleId);

    /**
     * 删除角色的所有权限
     */
    void deleteRolePermissions(@Param("roleId") Long roleId);

    /**
     * 为角色分配权限
     */
    void insertRolePermission(@Param("roleId") Long roleId, @Param("menuId") Long menuId,
            @Param("operationCode") String operationCode);
}
