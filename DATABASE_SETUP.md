# 数据库设置说明

## 🗄️ 数据库重建

由于我们简化了RBAC设计，移除了操作管理模块，需要重建数据库结构。

### 方法一：使用重建脚本（推荐）

1. **备份现有数据**（如果有重要数据）
   ```sql
   -- 备份现有数据库
   mysqldump -u root -p rbac_system > rbac_backup.sql
   ```

2. **执行重建脚本**
   ```sql
   -- 在MySQL中执行
   source src/main/resources/sql/recreate_database.sql
   ```

### 方法二：手动重建

1. **删除现有数据库**
   ```sql
   DROP DATABASE IF EXISTS rbac_system;
   ```

2. **执行新的初始化脚本**
   ```sql
   source src/main/resources/sql/init.sql
   ```

## 📋 新的数据库结构

### 表结构变化

| 表名 | 变化 | 说明 |
|------|------|------|
| `users` | 无变化 | 用户表保持不变 |
| `roles` | 无变化 | 角色表保持不变 |
| `menus` | 无变化 | 菜单表保持不变 |
| `permissions` | **重新设计** | 简化权限表，直接关联菜单和操作类型 |
| `user_roles` | 无变化 | 用户角色关联表保持不变 |
| `role_permissions` | **修改外键** | 现在关联到新的权限表 |
| `operations` | **删除** | 不再需要操作表 |
| `menu_operations` | **删除** | 不再需要菜单操作关联表 |

### 权限表新结构

```sql
CREATE TABLE permissions (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  permission_name VARCHAR(100) NOT NULL,        -- 权限名称
  permission_code VARCHAR(100) UNIQUE NOT NULL, -- 权限代码（如：user_management:create）
  menu_id BIGINT NOT NULL,                      -- 关联菜单ID
  operation_type ENUM('query', 'create', 'update', 'delete', 'export', 'print'), -- 操作类型
  description TEXT,                             -- 权限描述
  status ENUM('active', 'inactive') DEFAULT 'active',
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  deleted TINYINT DEFAULT 0,
  FOREIGN KEY (menu_id) REFERENCES menus(id) ON DELETE CASCADE
);
```

## 🔄 数据迁移

如果你有现有数据需要迁移，可以使用迁移脚本：

```sql
source src/main/resources/sql/migrate_to_simplified.sql
```

## ✅ 验证安装

执行以下查询验证数据库是否正确创建：

```sql
-- 检查表是否存在
SHOW TABLES;

-- 检查数据是否正确插入
SELECT COUNT(*) as user_count FROM users;
SELECT COUNT(*) as role_count FROM roles;
SELECT COUNT(*) as menu_count FROM menus;
SELECT COUNT(*) as permission_count FROM permissions;

-- 检查权限数据
SELECT p.permission_name, p.permission_code, m.menu_name, p.operation_type
FROM permissions p
JOIN menus m ON p.menu_id = m.id
ORDER BY m.sort_order, p.operation_type;
```

## 🚀 启动应用

数据库重建完成后，重新启动Spring Boot应用：

```bash
# 后端
mvn spring-boot:run

# 前端
cd frontend
npm run dev
```

## 📝 注意事项

1. **数据丢失**：重建数据库会删除所有现有数据
2. **备份重要**：如果有重要数据，请先备份
3. **权限更新**：新系统中权限代码格式为 `菜单代码:操作类型`
4. **测试登录**：默认管理员账号：`admin` / `admin123`

## 🔧 故障排除

如果遇到问题：

1. **检查MySQL连接**：确保MySQL服务正在运行
2. **检查权限**：确保数据库用户有创建/删除数据库的权限
3. **检查字符集**：确保使用UTF8MB4字符集
4. **查看日志**：检查应用启动日志中的错误信息
