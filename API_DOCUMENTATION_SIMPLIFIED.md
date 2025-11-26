# RBAC权限管理系统 API接口文档（简化版）

## 概述

本文档描述了简化版RBAC权限管理系统的RESTful API接口。系统采用前后端分离架构，后端提供RESTful API服务。

## 设计变更说明

### 简化内容
- **移除操作管理模块**：不再需要单独的操作管理接口
- **简化权限管理**：权限直接关联菜单和操作类型
- **优化数据结构**：减少表关联，提高查询效率

### 权限代码格式
```
格式：菜单代码:操作类型
示例：
- user_management:query    (用户管理-查询)
- user_management:create   (用户管理-创建)
- user_management:update   (用户管理-更新)
- user_management:delete   (用户管理-删除)
```

### 操作类型枚举
```sql
operation_type ENUM('query', 'create', 'update', 'delete', 'export', 'print')
```

## 基础信息

- **基础URL**: `http://localhost:8080/api`
- **认证方式**: JWT Token
- **数据格式**: JSON
- **字符编码**: UTF-8

## 通用响应格式

### 成功响应
```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    // 具体数据
  },
  "timestamp": "2024-01-01T12:00:00"
}
```

### 错误响应
```json
{
  "code": 400,
  "message": "错误信息",
  "data": null,
  "timestamp": "2024-01-01T12:00:00"
}
```

## 认证相关接口

### 1. 用户登录
- **URL**: `/auth/login`
- **方法**: `POST`
- **描述**: 用户登录获取JWT Token

#### 请求参数
```json
{
  "username": "admin",
  "password": "admin123"
}
```

#### 响应示例
```json
{
  "code": 200,
  "message": "登录成功",
  "data": {
    "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "userInfo": {
      "id": 1,
      "username": "admin",
      "realName": "系统管理员",
      "email": "admin@example.com",
      "phone": "13800138000",
      "status": "active"
    }
  }
}
```

### 2. 用户登出
- **URL**: `/auth/logout`
- **方法**: `POST`
- **描述**: 用户登出

### 3. 修改密码
- **URL**: `/auth/change-password`
- **方法**: `POST`
- **描述**: 修改用户密码

#### 请求参数
```json
{
  "oldPassword": "admin123",
  "newPassword": "newpassword123"
}
```

## 用户管理接口

### 1. 分页查询用户列表
- **URL**: `/users/page`
- **方法**: `GET`
- **描述**: 分页查询用户列表

#### 请求参数
| 参数 | 类型 | 必填 | 描述 |
|------|------|------|------|
| current | Integer | 否 | 当前页码，默认1 |
| size | Integer | 否 | 每页大小，默认10 |
| username | String | 否 | 用户名 |
| realName | String | 否 | 真实姓名 |
| status | String | 否 | 状态 |

#### 响应示例
```json
{
  "code": 200,
  "message": "查询成功",
  "data": {
    "records": [
      {
        "id": 1,
        "username": "admin",
        "realName": "系统管理员",
        "email": "admin@example.com",
        "phone": "13800138000",
        "status": "active",
        "createdAt": "2024-01-01T12:00:00"
      }
    ],
    "total": 1,
    "current": 1,
    "size": 10
  }
}
```

### 2. 根据ID查询用户
- **URL**: `/users/{id}`
- **方法**: `GET`
- **描述**: 根据ID查询用户详情

### 3. 创建用户
- **URL**: `/users`
- **方法**: `POST`
- **描述**: 创建新用户

#### 请求参数
```json
{
  "username": "testuser",
  "password": "password123",
  "realName": "测试用户",
  "email": "test@example.com",
  "phone": "13800138001",
  "status": "active"
}
```

### 4. 更新用户
- **URL**: `/users/{id}`
- **方法**: `PUT`
- **描述**: 更新用户信息

### 5. 删除用户
- **URL**: `/users/{id}`
- **方法**: `DELETE`
- **描述**: 删除用户

### 6. 分配用户角色
- **URL**: `/users/{id}/roles`
- **方法**: `PUT`
- **描述**: 为用户分配角色

#### 请求参数
```json
{
  "roleIds": [1, 2]
}
```

### 7. 获取用户角色
- **URL**: `/users/{id}/roles`
- **方法**: `GET`
- **描述**: 获取用户角色列表

## 角色管理接口

### 1. 分页查询角色列表
- **URL**: `/roles/page`
- **方法**: `GET`
- **描述**: 分页查询角色列表

### 2. 获取所有角色
- **URL**: `/roles/all`
- **方法**: `GET`
- **描述**: 获取所有角色列表

### 3. 根据ID查询角色
- **URL**: `/roles/{id}`
- **方法**: `GET`
- **描述**: 根据ID查询角色详情

### 4. 创建角色
- **URL**: `/roles`
- **方法**: `POST`
- **描述**: 创建新角色

#### 请求参数
```json
{
  "roleName": "测试角色",
  "roleCode": "test_role",
  "description": "测试角色描述",
  "status": "active"
}
```

### 5. 更新角色
- **URL**: `/roles/{id}`
- **方法**: `PUT`
- **描述**: 更新角色信息

### 6. 删除角色
- **URL**: `/roles/{id}`
- **方法**: `DELETE`
- **描述**: 删除角色

### 7. 分配角色权限
- **URL**: `/roles/{id}/permissions`
- **方法**: `PUT`
- **描述**: 为角色分配权限

#### 请求参数
```json
{
  "permissionIds": [1, 2, 3]
}
```

### 8. 获取角色权限
- **URL**: `/roles/{id}/permissions`
- **方法**: `GET`
- **描述**: 获取角色权限列表

## 菜单管理接口

### 1. 分页查询菜单列表
- **URL**: `/menus/page`
- **方法**: `GET`
- **描述**: 分页查询菜单列表

### 2. 获取所有菜单
- **URL**: `/menus/all`
- **方法**: `GET`
- **描述**: 获取所有菜单列表

### 3. 获取菜单树
- **URL**: `/menus/tree`
- **方法**: `GET`
- **描述**: 获取菜单树结构

### 4. 根据ID查询菜单
- **URL**: `/menus/{id}`
- **方法**: `GET`
- **描述**: 根据ID查询菜单详情

### 5. 创建菜单
- **URL**: `/menus`
- **方法**: `POST`
- **描述**: 创建新菜单

#### 请求参数
```json
{
  "menuName": "测试菜单",
  "menuCode": "test_menu",
  "parentId": 0,
  "menuType": "menu",
  "path": "/test",
  "icon": "Setting",
  "sortOrder": 1,
  "status": "active"
}
```

### 6. 更新菜单
- **URL**: `/menus/{id}`
- **方法**: `PUT`
- **描述**: 更新菜单信息

### 7. 删除菜单
- **URL**: `/menus/{id}`
- **方法**: `DELETE`
- **描述**: 删除菜单

## 权限管理接口（简化版）

### 1. 分页查询权限列表
- **URL**: `/permissions/page`
- **方法**: `GET`
- **描述**: 分页查询权限列表

#### 请求参数
| 参数 | 类型 | 必填 | 描述 |
|------|------|------|------|
| current | Integer | 否 | 当前页码，默认1 |
| size | Integer | 否 | 每页大小，默认10 |
| permissionName | String | 否 | 权限名称 |
| permissionCode | String | 否 | 权限代码 |
| menuId | Long | 否 | 菜单ID |
| operationType | String | 否 | 操作类型 |
| status | String | 否 | 状态 |

#### 响应示例
```json
{
  "code": 200,
  "message": "查询成功",
  "data": {
    "records": [
      {
        "id": 1,
        "permissionName": "用户管理-查询",
        "permissionCode": "user_management:query",
        "menuId": 2,
        "menuName": "用户管理",
        "operationType": "query",
        "description": "查看用户列表",
        "status": "active",
        "createdAt": "2024-01-01T12:00:00"
      }
    ],
    "total": 1,
    "current": 1,
    "size": 10
  }
}
```

### 2. 获取所有权限
- **URL**: `/permissions/all`
- **方法**: `GET`
- **描述**: 获取所有权限列表

### 3. 根据ID查询权限
- **URL**: `/permissions/{id}`
- **方法**: `GET`
- **描述**: 根据ID查询权限详情

### 4. 创建权限
- **URL**: `/permissions`
- **方法**: `POST`
- **描述**: 创建新权限

#### 请求参数
```json
{
  "permissionName": "用户管理-创建",
  "permissionCode": "user_management:create",
  "menuId": 2,
  "operationType": "create",
  "description": "创建用户权限",
  "status": "active"
}
```

### 5. 更新权限
- **URL**: `/permissions/{id}`
- **方法**: `PUT`
- **描述**: 更新权限信息

### 6. 删除权限
- **URL**: `/permissions/{id}`
- **方法**: `DELETE`
- **描述**: 删除权限

### 7. 分配角色权限
- **URL**: `/permissions/role/{roleId}`
- **方法**: `POST`
- **描述**: 为角色分配权限

#### 请求参数
```json
{
  "permissionIds": [1, 2, 3]
}
```

### 8. 获取角色权限
- **URL**: `/permissions/roles/{roleId}`
- **方法**: `GET`
- **描述**: 获取角色权限列表

## 数据模型

### UserDTO（用户数据传输对象）
```json
{
  "id": 1,
  "username": "admin",
  "realName": "系统管理员",
  "email": "admin@example.com",
  "phone": "13800138000",
  "status": "active",
  "createdAt": "2024-01-01T12:00:00"
}
```

### RoleDTO（角色数据传输对象）
```json
{
  "id": 1,
  "roleName": "超级管理员",
  "roleCode": "super_admin",
  "description": "拥有所有权限",
  "status": "active",
  "createdAt": "2024-01-01T12:00:00"
}
```

### MenuDTO（菜单数据传输对象）
```json
{
  "id": 1,
  "menuName": "系统管理",
  "menuCode": "system",
  "parentId": 0,
  "menuType": "menu",
  "path": "/system",
  "icon": "Setting",
  "sortOrder": 1,
  "status": "active",
  "createdAt": "2024-01-01T12:00:00"
}
```

### PermissionDTO（权限数据传输对象）
```json
{
  "id": 1,
  "permissionName": "用户管理-查询",
  "permissionCode": "user_management:query",
  "menuId": 2,
  "menuName": "用户管理",
  "operationType": "query",
  "description": "查看用户列表",
  "status": "active",
  "createdAt": "2024-01-01T12:00:00"
}
```

## 错误码说明

| 错误码 | 说明 |
|--------|------|
| 200 | 成功 |
| 400 | 请求参数错误 |
| 401 | 未授权（Token无效或过期） |
| 403 | 禁止访问（权限不足） |
| 404 | 资源不存在 |
| 500 | 服务器内部错误 |

## 权限代码列表

### 用户管理权限
- `user_management:query` - 用户管理-查询
- `user_management:create` - 用户管理-创建
- `user_management:update` - 用户管理-更新
- `user_management:delete` - 用户管理-删除
- `user_management:export` - 用户管理-导出

### 角色管理权限
- `role_management:query` - 角色管理-查询
- `role_management:create` - 角色管理-创建
- `role_management:update` - 角色管理-更新
- `role_management:delete` - 角色管理-删除

### 菜单管理权限
- `menu_management:query` - 菜单管理-查询
- `menu_management:create` - 菜单管理-创建
- `menu_management:update` - 菜单管理-更新
- `menu_management:delete` - 菜单管理-删除

### 权限管理权限
- `permission_management:query` - 权限管理-查询
- `permission_management:create` - 权限管理-创建
- `permission_management:update` - 权限管理-更新
- `permission_management:delete` - 权限管理-删除

## 注意事项

1. **认证要求**：除登录接口外，所有接口都需要在请求头中携带JWT Token
2. **权限验证**：每个接口都有对应的权限要求，需要用户具备相应权限才能访问
3. **数据格式**：所有请求和响应数据都使用JSON格式
4. **分页参数**：分页查询接口支持current（当前页）和size（每页大小）参数
5. **状态管理**：所有实体都支持active（激活）和inactive（禁用）状态
6. **逻辑删除**：删除操作采用逻辑删除，不会物理删除数据
