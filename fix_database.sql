-- 修复数据库表结构
USE rbac_system;
-- 1. 先删除现有的role_permissions表
DROP TABLE IF EXISTS role_permissions;
-- 2. 重新创建role_permissions表，使用operation_code而不是operation_id
CREATE TABLE role_permissions (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
  role_id BIGINT NOT NULL COMMENT '角色ID',
  menu_id BIGINT NOT NULL COMMENT '菜单ID',
  operation_code VARCHAR(50) NOT NULL COMMENT '操作代码',
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  UNIQUE KEY unique_role_permission (role_id, menu_id, operation_code),
  FOREIGN KEY (role_id) REFERENCES roles(id) ON DELETE CASCADE,
  FOREIGN KEY (menu_id) REFERENCES menus(id) ON DELETE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '角色权限表';
-- 3. 为超级管理员角色分配所有权限
INSERT INTO role_permissions (role_id, menu_id, operation_code)
SELECT r.id,
  m.id,
  'query'
FROM roles r,
  menus m
WHERE r.role_code = 'super_admin'
  AND m.status = 'active'
UNION ALL
SELECT r.id,
  m.id,
  'create'
FROM roles r,
  menus m
WHERE r.role_code = 'super_admin'
  AND m.status = 'active'
UNION ALL
SELECT r.id,
  m.id,
  'update'
FROM roles r,
  menus m
WHERE r.role_code = 'super_admin'
  AND m.status = 'active'
UNION ALL
SELECT r.id,
  m.id,
  'delete'
FROM roles r,
  menus m
WHERE r.role_code = 'super_admin'
  AND m.status = 'active'
UNION ALL
SELECT r.id,
  m.id,
  'export'
FROM roles r,
  menus m
WHERE r.role_code = 'super_admin'
  AND m.status = 'active'
UNION ALL
SELECT r.id,
  m.id,
  'print'
FROM roles r,
  menus m
WHERE r.role_code = 'super_admin'
  AND m.status = 'active';