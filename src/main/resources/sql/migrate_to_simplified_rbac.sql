-- 迁移到简化RBAC模型
-- 将传统的"菜单+操作+权限"三层结构简化为"菜单+权限"两层结构

USE rbac_system;

-- 1. 修改角色权限表结构，将operation_id改为operation_code
ALTER TABLE role_permissions 
DROP FOREIGN KEY role_permissions_ibfk_3;

ALTER TABLE role_permissions 
DROP COLUMN operation_id,
ADD COLUMN operation_code VARCHAR(50) NOT NULL COMMENT '操作代码' AFTER menu_id;

-- 2. 删除操作表（不再需要）
DROP TABLE IF EXISTS operations;

-- 3. 删除菜单操作关联表（不再需要）
DROP TABLE IF EXISTS menu_operations;

-- 4. 为超级管理员角色分配所有权限（使用操作代码）
INSERT INTO role_permissions (role_id, menu_id, operation_code)
SELECT r.id, m.id, 'query'
FROM roles r, menus m
WHERE r.role_code = 'super_admin' AND m.status = 'active'

UNION ALL

SELECT r.id, m.id, 'create'
FROM roles r, menus m
WHERE r.role_code = 'super_admin' AND m.status = 'active'

UNION ALL

SELECT r.id, m.id, 'update'
FROM roles r, menus m
WHERE r.role_code = 'super_admin' AND m.status = 'active'

UNION ALL

SELECT r.id, m.id, 'delete'
FROM roles r, menus m
WHERE r.role_code = 'super_admin' AND m.status = 'active'

UNION ALL

SELECT r.id, m.id, 'export'
FROM roles r, menus m
WHERE r.role_code = 'super_admin' AND m.status = 'active'

UNION ALL

SELECT r.id, m.id, 'print'
FROM roles r, menus m
WHERE r.role_code = 'super_admin' AND m.status = 'active';

-- 5. 添加唯一约束
ALTER TABLE role_permissions 
ADD UNIQUE KEY unique_role_permission (role_id, menu_id, operation_code);

-- 6. 更新菜单表，移除操作管理菜单
UPDATE menus SET status = 'inactive' WHERE menu_code = 'operation_management';

-- 7. 添加权限管理菜单（如果不存在）
INSERT IGNORE INTO menus (menu_name, menu_code, parent_id, menu_type, path, icon, sort_order)
VALUES ('权限管理', 'permission_management', 1, 'menu', '/system/permissions', 'safety', 5);
