-- 迁移到简化版RBAC设计
-- 备份现有数据
CREATE TABLE IF NOT EXISTS operations_backup AS
SELECT *
FROM operations;
CREATE TABLE IF NOT EXISTS menu_operations_backup AS
SELECT *
FROM menu_operations;
-- 删除旧表
DROP TABLE IF EXISTS menu_operations;
DROP TABLE IF EXISTS operations;
-- 创建新的权限表
CREATE TABLE IF NOT EXISTS permissions_new (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
  permission_name VARCHAR(100) NOT NULL COMMENT '权限名称',
  permission_code VARCHAR(100) UNIQUE NOT NULL COMMENT '权限代码',
  menu_id BIGINT NOT NULL COMMENT '关联菜单ID',
  operation_type ENUM(
    'query',
    'create',
    'update',
    'delete',
    'export',
    'print'
  ) NOT NULL COMMENT '操作类型',
  description TEXT COMMENT '权限描述',
  status ENUM('active', 'inactive') DEFAULT 'active' COMMENT '状态',
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  deleted TINYINT DEFAULT 0 COMMENT '逻辑删除标志',
  FOREIGN KEY (menu_id) REFERENCES menus(id) ON DELETE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '权限表';
-- 迁移现有权限数据
INSERT INTO permissions_new (
    permission_name,
    permission_code,
    menu_id,
    operation_type,
    description,
    status
  )
SELECT CONCAT(m.menu_name, '-', o.operation_name) as permission_name,
  CONCAT(m.menu_code, ':', o.operation_code) as permission_code,
  m.id as menu_id,
  o.operation_code as operation_type,
  CONCAT(m.menu_name, o.operation_name, '权限') as description,
  'active' as status
FROM menus m
  CROSS JOIN operations_backup o
WHERE m.status = 'active'
  AND o.status = 'active';
-- 更新角色权限关联表
-- 先删除旧的关联
DELETE FROM role_permissions;
-- 重新建立关联
INSERT INTO role_permissions (role_id, permission_id)
SELECT rp.role_id,
  pn.id
FROM role_permissions_backup rp
  JOIN menu_operations_backup mo ON rp.menu_id = mo.menu_id
  AND rp.operation_id = mo.operation_id
  JOIN permissions_new pn ON mo.menu_id = pn.menu_id
  AND mo.operation_id = (
    SELECT id
    FROM operations_backup
    WHERE operation_code = pn.operation_type
  );
-- 重命名表
DROP TABLE IF EXISTS permissions;
RENAME TABLE permissions_new TO permissions;
-- 清理备份表（可选，建议保留一段时间）
-- DROP TABLE IF EXISTS operations_backup;
-- DROP TABLE IF EXISTS menu_operations_backup;