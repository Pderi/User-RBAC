-- 删除现有数据库（如果存在）
DROP DATABASE IF EXISTS rbac_system;
-- 创建数据库
CREATE DATABASE rbac_system DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE rbac_system;
-- 用户表
CREATE TABLE IF NOT EXISTS users (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
  username VARCHAR(50) UNIQUE NOT NULL COMMENT '用户名',
  password VARCHAR(255) NOT NULL COMMENT '密码',
  email VARCHAR(100) UNIQUE COMMENT '邮箱',
  real_name VARCHAR(50) COMMENT '真实姓名',
  phone VARCHAR(20) COMMENT '手机号',
  status ENUM('active', 'inactive') DEFAULT 'active' COMMENT '状态',
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  deleted TINYINT DEFAULT 0 COMMENT '逻辑删除标志'
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '用户表';
-- 角色表
CREATE TABLE IF NOT EXISTS roles (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
  role_name VARCHAR(50) UNIQUE NOT NULL COMMENT '角色名称',
  role_code VARCHAR(50) UNIQUE NOT NULL COMMENT '角色代码',
  description TEXT COMMENT '角色描述',
  status ENUM('active', 'inactive') DEFAULT 'active' COMMENT '状态',
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  deleted TINYINT DEFAULT 0 COMMENT '逻辑删除标志'
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '角色表';
-- 菜单表
CREATE TABLE IF NOT EXISTS menus (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
  menu_name VARCHAR(100) NOT NULL COMMENT '菜单名称',
  menu_code VARCHAR(50) UNIQUE NOT NULL COMMENT '菜单代码',
  parent_id BIGINT DEFAULT 0 COMMENT '父菜单ID',
  menu_type ENUM('menu', 'button') DEFAULT 'menu' COMMENT '菜单类型',
  path VARCHAR(200) COMMENT '路由路径',
  icon VARCHAR(50) COMMENT '图标',
  sort_order INT DEFAULT 0 COMMENT '排序',
  status ENUM('active', 'inactive') DEFAULT 'active' COMMENT '状态',
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  deleted TINYINT DEFAULT 0 COMMENT '逻辑删除标志'
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '菜单表';
-- 操作表
CREATE TABLE IF NOT EXISTS operations (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
  operation_name VARCHAR(100) NOT NULL COMMENT '操作名称',
  operation_code VARCHAR(50) UNIQUE NOT NULL COMMENT '操作代码',
  description TEXT COMMENT '操作描述',
  status ENUM('active', 'inactive') DEFAULT 'active' COMMENT '状态',
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  deleted TINYINT DEFAULT 0 COMMENT '逻辑删除标志'
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '操作表';
-- 用户角色关联表
CREATE TABLE IF NOT EXISTS user_roles (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
  user_id BIGINT NOT NULL COMMENT '用户ID',
  role_id BIGINT NOT NULL COMMENT '角色ID',
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  UNIQUE KEY unique_user_role (user_id, role_id),
  FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
  FOREIGN KEY (role_id) REFERENCES roles(id) ON DELETE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '用户角色关联表';
-- 角色菜单关联表
CREATE TABLE IF NOT EXISTS role_menus (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
  role_id BIGINT NOT NULL COMMENT '角色ID',
  menu_id BIGINT NOT NULL COMMENT '菜单ID',
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  UNIQUE KEY unique_role_menu (role_id, menu_id),
  FOREIGN KEY (role_id) REFERENCES roles(id) ON DELETE CASCADE,
  FOREIGN KEY (menu_id) REFERENCES menus(id) ON DELETE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '角色菜单关联表';
-- 菜单操作关联表
CREATE TABLE IF NOT EXISTS menu_operations (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
  menu_id BIGINT NOT NULL COMMENT '菜单ID',
  operation_id BIGINT NOT NULL COMMENT '操作ID',
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  UNIQUE KEY unique_menu_operation (menu_id, operation_id),
  FOREIGN KEY (menu_id) REFERENCES menus(id) ON DELETE CASCADE,
  FOREIGN KEY (operation_id) REFERENCES operations(id) ON DELETE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '菜单操作关联表';
-- 角色权限表（角色对菜单操作的权限）
CREATE TABLE IF NOT EXISTS role_permissions (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
  role_id BIGINT NOT NULL COMMENT '角色ID',
  menu_id BIGINT NOT NULL COMMENT '菜单ID',
  operation_id BIGINT NOT NULL COMMENT '操作ID',
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  UNIQUE KEY unique_role_permission (role_id, menu_id, operation_id),
  FOREIGN KEY (role_id) REFERENCES roles(id) ON DELETE CASCADE,
  FOREIGN KEY (menu_id) REFERENCES menus(id) ON DELETE CASCADE,
  FOREIGN KEY (operation_id) REFERENCES operations(id) ON DELETE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '角色权限表';
-- 插入初始数据
-- 插入默认管理员用户（密码：admin123）
INSERT INTO users (username, password, email, real_name, phone)
VALUES (
    'admin',
    'admin123',
    'admin@example.com',
    '系统管理员',
    '13800138000'
  );
-- 插入默认角色
INSERT INTO roles (role_name, role_code, description)
VALUES ('超级管理员', 'super_admin', '拥有所有权限'),
  ('普通管理员', 'admin', '拥有大部分管理权限'),
  ('普通用户', 'user', '基础用户权限');
-- 插入默认菜单
INSERT INTO menus (
    menu_name,
    menu_code,
    parent_id,
    menu_type,
    path,
    icon,
    sort_order
  )
VALUES (
    '系统管理',
    'system',
    0,
    'menu',
    '/system',
    'setting',
    1
  ),
  (
    '用户管理',
    'user_management',
    1,
    'menu',
    '/system/users',
    'user',
    1
  ),
  (
    '角色管理',
    'role_management',
    1,
    'menu',
    '/system/roles',
    'team',
    2
  ),
  (
    '菜单管理',
    'menu_management',
    1,
    'menu',
    '/system/menus',
    'menu',
    3
  ),
  (
    '操作管理',
    'operation_management',
    1,
    'menu',
    '/system/operations',
    'tool',
    4
  ),
  (
    '权限管理',
    'permission_management',
    1,
    'menu',
    '/system/permissions',
    'safety',
    5
  );
-- 插入默认操作
INSERT INTO operations (operation_name, operation_code, description)
VALUES ('查询', 'query', '查看数据权限'),
  ('新增', 'create', '创建数据权限'),
  ('修改', 'update', '修改数据权限'),
  ('删除', 'delete', '删除数据权限'),
  ('导出', 'export', '导出数据权限'),
  ('打印', 'print', '打印数据权限');
-- 给管理员分配超级管理员角色
INSERT INTO user_roles (user_id, role_id)
SELECT u.id,
  r.id
FROM users u,
  roles r
WHERE u.username = 'admin'
  AND r.role_code = 'super_admin';
-- 给超级管理员分配所有菜单的所有操作权限
INSERT INTO role_permissions (role_id, menu_id, operation_id)
SELECT r.id,
  m.id,
  o.id
FROM roles r,
  menus m,
  operations o
WHERE r.role_code = 'super_admin'
  AND m.status = 'active'
  AND o.status = 'active';