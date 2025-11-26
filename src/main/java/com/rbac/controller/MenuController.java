package com.rbac.controller;

import com.rbac.common.PageResult;
import com.rbac.common.Result;
import com.rbac.dto.MenuDTO;
import com.rbac.service.MenuService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

/**
 * 菜单管理控制器
 * 
 * @author System
 * @since 2024-01-01
 */
@Slf4j
@RestController
@RequestMapping("/api/menus")
@RequiredArgsConstructor
@Validated
public class MenuController {

  private final MenuService menuService;

  /**
   * 分页查询菜单列表
   */
  @PreAuthorize("hasAuthority('menu_management:query')")
  @GetMapping("/page")
  public Result<PageResult<MenuDTO>> getMenuPage(
      @RequestParam(defaultValue = "1") Integer current,
      @RequestParam(defaultValue = "10") Integer size,
      @RequestParam(required = false) String menuName,
      @RequestParam(required = false) String menuCode,
      @RequestParam(required = false) String status) {

    PageResult<MenuDTO> result = menuService.getMenuPage(current.longValue(), size.longValue(), menuName, menuCode,
        status);
    return Result.success(result);
  }

  /**
   * 获取菜单树
   */
  @PreAuthorize("hasAuthority('menu_management:query')")
  @GetMapping
  public Result<List<MenuDTO>> getMenuTree() {
    List<MenuDTO> menus = menuService.getMenuTree();
    return Result.success(menus);
  }

  /**
   * 获取所有菜单（平铺结构）
   */
  @PreAuthorize("hasAuthority('menu_management:query')")
  @GetMapping("/flat")
  public Result<List<MenuDTO>> getAllMenus() {
    List<MenuDTO> menus = menuService.getAllMenus();
    return Result.success(menus);
  }

  /**
   * 根据ID查询菜单详情
   */
  @PreAuthorize("hasAuthority('menu_management:query')")
  @GetMapping("/{id}")
  public Result<MenuDTO> getMenuById(@PathVariable Long id) {
    MenuDTO menu = menuService.getMenuById(id);
    return Result.success(menu);
  }

  /**
   * 创建菜单
   */
  @PreAuthorize("hasAuthority('menu_management:create')")
  @PostMapping
  public Result<Void> createMenu(@Valid @RequestBody MenuDTO menuDTO) {
    menuService.createMenu(menuDTO);
    return Result.success("菜单创建成功");
  }

  /**
   * 更新菜单
   */
  @PreAuthorize("hasAuthority('menu_management:update')")
  @PutMapping("/{id}")
  public Result<Void> updateMenu(@PathVariable Long id, @Valid @RequestBody MenuDTO menuDTO) {
    menuService.updateMenu(id, menuDTO);
    return Result.success("菜单更新成功");
  }

  /**
   * 删除菜单
   */
  @PreAuthorize("hasAuthority('menu_management:delete')")
  @DeleteMapping("/{id}")
  public Result<Void> deleteMenu(@PathVariable Long id) {
    menuService.deleteMenu(id);
    return Result.success("菜单删除成功");
  }

  /**
   * 根据用户ID查询用户菜单
   */
  @PreAuthorize("isAuthenticated()")
  @GetMapping("/user/{userId}")
  public Result<List<MenuDTO>> getUserMenus(@PathVariable Long userId) {
    List<MenuDTO> menus = menuService.getUserMenus(userId);
    return Result.success(menus);
  }

  /**
   * 根据角色ID查询角色菜单
   */
  @PreAuthorize("hasAuthority('role_management:query')")
  @GetMapping("/roles/{roleId}")
  public Result<List<MenuDTO>> getRoleMenus(@PathVariable Long roleId) {
    List<MenuDTO> menus = menuService.getRoleMenus(roleId);
    return Result.success(menus);
  }
}