-- 重建数据库脚本
-- 注意：此脚本会删除所有现有数据，请谨慎使用！
-- 删除现有数据库（如果存在）
DROP DATABASE IF EXISTS rbac_system;
-- 创建新数据库
CREATE DATABASE rbac_system DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE rbac_system;
-- 用户表
CREATE TABLE users (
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
CREATE TABLE roles (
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
CREATE TABLE menus (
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
-- 权限表（简化版：直接存储权限代码）
CREATE TABLE permissions (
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
-- 用户角色关联表
CREATE TABLE user_roles (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
  user_id BIGINT NOT NULL COMMENT '用户ID',
  role_id BIGINT NOT NULL COMMENT '角色ID',
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  UNIQUE KEY unique_user_role (user_id, role_id),
  FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
  FOREIGN KEY (role_id) REFERENCES roles(id) ON DELETE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '用户角色关联表';
-- 角色权限关联表
CREATE TABLE role_permissions (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
  role_id BIGINT NOT NULL COMMENT '角色ID',
  permission_id BIGINT NOT NULL COMMENT '权限ID',
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  UNIQUE KEY unique_role_permission (role_id, permission_id),
  FOREIGN KEY (role_id) REFERENCES roles(id) ON DELETE CASCADE,
  FOREIGN KEY (permission_id) REFERENCES permissions(id) ON DELETE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '角色权限关联表';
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
    'Setting',
    1
  ),
  (
    '用户管理',
    'user_management',
    1,
    'menu',
    '/users',
    'User',
    1
  ),
  (
    '角色管理',
    'role_management',
    1,
    'menu',
    '/roles',
    'UserFilled',
    2
  ),
  (
    '菜单管理',
    'menu_management',
    1,
    'menu',
    '/menus',
    'Menu',
    3
  ),
  (
    '权限管理',
    'permission_management',
    1,
    'menu',
    '/permissions',
    'Lock',
    4
  );
-- 插入默认权限
INSERT INTO permissions (
    permission_name,
    permission_code,
    menu_id,
    operation_type,
    description
  )
VALUES -- 用户管理权限
  (
    '用户管理-查询',
    'user_management:query',
    2,
    'query',
    '查看用户列表'
  ),
  (
    '用户管理-创建',
    'user_management:create',
    2,
    'create',
    '创建用户'
  ),
  (
    '用户管理-更新',
    'user_management:update',
    2,
    'update',
    '更新用户信息'
  ),
  (
    '用户管理-删除',
    'user_management:delete',
    2,
    'delete',
    '删除用户'
  ),
  (
    '用户管理-导出',
    'user_management:export',
    2,
    'export',
    '导出用户数据'
  ),
  -- 角色管理权限
  (
    '角色管理-查询',
    'role_management:query',
    3,
    'query',
    '查看角色列表'
  ),
  (
    '角色管理-创建',
    'role_management:create',
    3,
    'create',
    '创建角色'
  ),
  (
    '角色管理-更新',
    'role_management:update',
    3,
    'update',
    '更新角色信息'
  ),
  (
    '角色管理-删除',
    'role_management:delete',
    3,
    'delete',
    '删除角色'
  ),
  -- 菜单管理权限
  (
    '菜单管理-查询',
    'menu_management:query',
    4,
    'query',
    '查看菜单列表'
  ),
  (
    '菜单管理-创建',
    'menu_management:create',
    4,
    'create',
    '创建菜单'
  ),
  (
    '菜单管理-更新',
    'menu_management:update',
    4,
    'update',
    '更新菜单信息'
  ),
  (
    '菜单管理-删除',
    'menu_management:delete',
    4,
    'delete',
    '删除菜单'
  ),
  -- 权限管理权限
  (
    '权限管理-查询',
    'permission_management:query',
    5,
    'query',
    '查看权限列表'
  ),
  (
    '权限管理-创建',
    'permission_management:create',
    5,
    'create',
    '创建权限'
  ),
  (
    '权限管理-更新',
    'permission_management:update',
    5,
    'update',
    '更新权限信息'
  ),
  (
    '权限管理-删除',
    'permission_management:delete',
    5,
    'delete',
    '删除权限'
  );
-- 给管理员分配超级管理员角色
INSERT INTO user_roles (user_id, role_id)
SELECT u.id,
  r.id
FROM users u,
  roles r
WHERE u.username = 'admin'
  AND r.role_code = 'super_admin';
-- 给超级管理员分配所有权限
INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id,
  p.id
FROM roles r,
  permissions p
WHERE r.role_code = 'super_admin'
  AND p.status = 'active';
-- 显示创建结果
SELECT 'Database and tables created successfully!' as message;
SELECT COUNT(*) as user_count
FROM users;
SELECT COUNT(*) as role_count
FROM roles;
SELECT COUNT(*) as menu_count
FROM menus;
SELECT COUNT(*) as permission_count
FROM permissions;