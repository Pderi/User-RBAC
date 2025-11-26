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
  "password": "123456"
}
```

#### 响应示例
```json
{
  "code": 200,
  "message": "登录成功",
  "data": {
    "token": "eyJhbGciOiJIUzUxMiJ9...",
    "username": "admin"
  }
}
```

### 2. 用户登出
- **URL**: `/auth/logout`
- **方法**: `POST`
- **描述**: 用户登出

#### 响应示例
```json
{
  "code": 200,
  "message": "登出成功",
  "data": null
}
```

### 3. 获取当前用户信息
- **URL**: `/auth/me`
- **方法**: `GET`
- **描述**: 获取当前登录用户信息

#### 响应示例
```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "id": 1,
    "username": "admin",
    "email": "admin@example.com",
    "realName": "系统管理员",
    "phone": "13800138000",
    "status": "active",
    "permissions": [
      "user_management:query",
      "user_management:create",
      "user_management:update",
      "user_management:delete"
    ]
  }
}
```

### 4. 修改密码
- **URL**: `/auth/password`
- **方法**: `PUT`
- **描述**: 修改当前用户密码

#### 请求参数
```json
{
  "oldPassword": "123456",
  "newPassword": "newpassword"
}
```

## 用户管理接口

### 1. 分页查询用户列表
- **URL**: `/users`
- **方法**: `GET`
- **描述**: 分页查询用户列表

#### 请求参数
| 参数名 | 类型 | 必填 | 描述 |
|--------|------|------|------|
| current | Integer | 否 | 当前页码，默认1 |
| size | Integer | 否 | 每页大小，默认10 |
| username | String | 否 | 用户名（模糊查询） |
| realName | String | 否 | 真实姓名（模糊查询） |
| status | String | 否 | 状态筛选 |

#### 响应示例
```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "records": [
      {
        "id": 1,
        "username": "admin",
        "realName": "系统管理员",
        "email": "admin@example.com",
        "phone": "13800138000",
        "status": "active",
        "createTime": "2024-01-01T12:00:00",
        "updateTime": "2024-01-01T12:00:00",
        "roles": [
          {
            "id": 1,
            "roleName": "超级管理员",
            "roleCode": "SUPER_ADMIN"
          }
        ]
      }
    ],
    "total": 1,
    "current": 1,
    "size": 10,
    "pages": 1
  }
}
```

### 2. 根据ID查询用户详情
- **URL**: `/users/{id}`
- **方法**: `GET`
- **描述**: 根据用户ID查询用户详情

#### 路径参数
| 参数名 | 类型 | 必填 | 描述 |
|--------|------|------|------|
| id | Long | 是 | 用户ID |

### 3. 创建用户
- **URL**: `/users`
- **方法**: `POST`
- **描述**: 创建新用户

#### 请求参数
```json
{
  "username": "testuser",
  "password": "123456",
  "email": "test@example.com",
  "realName": "测试用户",
  "phone": "13800138001",
  "roleIds": [1, 2]
}
```

### 4. 更新用户
- **URL**: `/users/{id}`
- **方法**: `PUT`
- **描述**: 更新用户信息

#### 请求参数
```json
{
  "email": "newemail@example.com",
  "realName": "新姓名",
  "phone": "13800138002",
  "roleIds": [1, 3]
}
```

### 5. 删除用户
- **URL**: `/users/{id}`
- **方法**: `DELETE`
- **描述**: 删除用户

### 6. 重置用户密码
- **URL**: `/users/{id}/reset-password`
- **方法**: `PUT`
- **描述**: 重置用户密码

#### 请求参数
```json
{
  "newPassword": "newpassword"
}
```

### 7. 分配用户角色
- **URL**: `/users/{id}/roles`
- **方法**: `PUT`
- **描述**: 为用户分配角色

#### 请求参数
```json
{
  "roleIds": [1, 2, 3]
}
```

### 8. 获取用户权限
- **URL**: `/users/{id}/permissions`
- **方法**: `GET`
- **描述**: 获取用户权限列表

### 9. 检查用户权限
- **URL**: `/users/{id}/check-permission`
- **方法**: `POST`
- **描述**: 检查用户是否有特定权限

#### 请求参数
```json
{
  "menuCode": "user_management",
  "operationCode": "create"
}
```

## 角色管理接口

### 1. 分页查询角色列表
- **URL**: `/roles/page`
- **方法**: `GET`
- **描述**: 分页查询角色列表

#### 请求参数
| 参数名 | 类型 | 必填 | 描述 |
|--------|------|------|------|
| current | Integer | 否 | 当前页码，默认1 |
| size | Integer | 否 | 每页大小，默认10 |
| roleName | String | 否 | 角色名称（模糊查询） |
| roleCode | String | 否 | 角色代码（模糊查询） |
| status | String | 否 | 状态筛选 |

### 2. 获取所有角色
- **URL**: `/roles/all`
- **方法**: `GET`
- **描述**: 获取所有角色（用于下拉选择）

### 3. 根据ID查询角色详情
- **URL**: `/roles/{id}`
- **方法**: `GET`
- **描述**: 根据角色ID查询角色详情

### 4. 创建角色
- **URL**: `/roles`
- **方法**: `POST`
- **描述**: 创建新角色

#### 请求参数
```json
{
  "roleName": "测试角色",
  "roleCode": "TEST_ROLE",
  "description": "测试角色描述",
  "permissionIds": [1, 2, 3]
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
  "permissions": [
    {
      "menuId": 1,
      "operationId": 1
    },
    {
      "menuId": 1,
      "operationId": 2
    }
  ]
}
```

## 菜单管理接口

### 1. 分页查询菜单列表
- **URL**: `/menus/page`
- **方法**: `GET`
- **描述**: 分页查询菜单列表

### 2. 获取菜单树
- **URL**: `/menus`
- **方法**: `GET`
- **描述**: 获取菜单树结构

### 3. 获取所有菜单（平铺结构）
- **URL**: `/menus/flat`
- **方法**: `GET`
- **描述**: 获取所有菜单（平铺结构）

### 4. 根据ID查询菜单详情
- **URL**: `/menus/{id}`
- **方法**: `GET`
- **描述**: 根据菜单ID查询菜单详情

### 5. 创建菜单
- **URL**: `/menus`
- **方法**: `POST`
- **描述**: 创建新菜单

#### 请求参数
```json
{
  "menuName": "用户管理",
  "menuCode": "user_management",
  "parentId": 0,
  "menuType": "menu",
  "path": "/users",
  "icon": "user",
  "sortOrder": 1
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

### 8. 根据用户ID查询用户菜单
- **URL**: `/menus/user/{userId}`
- **方法**: `GET`
- **描述**: 根据用户ID查询用户可访问的菜单

### 9. 根据角色ID查询角色菜单
- **URL**: `/menus/roles/{roleId}`
- **方法**: `GET`
- **描述**: 根据角色ID查询角色可访问的菜单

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

### 1. 分页查询权限列表
- **URL**: `/permissions/page`
- **方法**: `GET`
- **描述**: 分页查询权限列表

### 2. 获取权限树
- **URL**: `/permissions/tree`
- **方法**: `GET`
- **描述**: 获取权限树结构

### 3. 获取角色权限
- **URL**: `/permissions/roles/{roleId}`
- **方法**: `GET`
- **描述**: 获取角色权限列表

### 4. 获取用户权限
- **URL**: `/permissions/user/{userId}`
- **方法**: `GET`
- **描述**: 获取用户权限列表

### 5. 分配角色权限
- **URL**: `/permissions/role/{roleId}`
- **方法**: `POST`
- **描述**: 为角色分配权限

#### 请求参数
```json
{
  "permissions": [
    {
      "menuId": 1,
      "operationId": 1
    }
  ]
}
```

### 6. 分配用户角色
- **URL**: `/permissions/user/{userId}/roles`
- **方法**: `POST`
- **描述**: 为用户分配角色

#### 请求参数
```json
{
  "roleIds": [1, 2, 3]
}
```

### 7. 检查权限
- **URL**: `/permissions/check`
- **方法**: `POST`
- **描述**: 检查当前用户是否有特定权限

#### 请求参数
```json
{
  "menuCode": "user_management",
  "operationCode": "create"
}
```

## 错误码说明

| 错误码 | 描述 |
|--------|------|
| 200 | 操作成功 |
| 400 | 请求参数错误 |
| 401 | 未认证或认证失败 |
| 403 | 无权限访问 |
| 404 | 资源不存在 |
| 500 | 服务器内部错误 |

## 数据模型

### UserDTO（用户数据传输对象）
```json
{
  "id": 1,
  "username": "admin",
  "password": "123456",
  "email": "admin@example.com",
  "realName": "系统管理员",
  "phone": "13800138000",
  "status": "active",
  "createTime": "2024-01-01T12:00:00",
  "updateTime": "2024-01-01T12:00:00",
  "roleIds": [1, 2],
  "roles": [
    {
      "id": 1,
      "roleName": "超级管理员",
      "roleCode": "SUPER_ADMIN"
    }
  ],
  "permissions": [
    {
      "id": 1,
      "permissionName": "用户查询",
      "permissionCode": "user_management:query"
    }
  ]
}
```

### RoleDTO（角色数据传输对象）
```json
{
  "id": 1,
  "roleName": "超级管理员",
  "roleCode": "SUPER_ADMIN",
  "description": "系统超级管理员",
  "status": "active",
  "createTime": "2024-01-01T12:00:00",
  "updateTime": "2024-01-01T12:00:00",
  "permissionIds": [1, 2, 3],
  "permissions": [
    {
      "id": 1,
      "permissionName": "用户查询",
      "permissionCode": "user_management:query"
    }
  ]
}
```

### MenuDTO（菜单数据传输对象）
```json
{
  "id": 1,
  "menuName": "用户管理",
  "menuCode": "user_management",
  "parentId": 0,
  "menuType": "menu",
  "path": "/users",
  "icon": "user",
  "sortOrder": 1,
  "status": "active",
  "createTime": "2024-01-01T12:00:00",
  "updateTime": "2024-01-01T12:00:00",
  "children": [
    {
      "id": 2,
      "menuName": "用户列表",
      "menuCode": "user_list",
      "parentId": 1,
      "menuType": "menu",
      "path": "/users/list",
      "icon": "list",
      "sortOrder": 1
    }
  ],
  "operations": [
    {
      "id": 1,
      "operationName": "查询",
      "operationCode": "query"
    }
  ]
}
```

### OperationDTO（操作数据传输对象）
```json
{
  "id": 1,
  "operationName": "查询",
  "operationCode": "query",
  "menuId": 1,
  "description": "查询操作",
  "status": "active",
  "createTime": "2024-01-01T12:00:00",
  "updateTime": "2024-01-01T12:00:00"
}
```

### PermissionDTO（权限数据传输对象）
```json
{
  "id": 1,
  "permissionName": "用户查询",
  "permissionCode": "user_management:query",
  "menuId": 1,
  "operationId": 1,
  "description": "用户查询权限",
  "status": "active",
  "createTime": "2024-01-01T12:00:00",
  "updateTime": "2024-01-01T12:00:00"
}
```

## 使用说明

1. **认证**: 除登录接口外，所有接口都需要在请求头中携带JWT Token
   ```
   Authorization: Bearer <token>
   ```

2. **分页查询**: 分页查询接口支持以下参数
   - `current`: 当前页码（从1开始）
   - `size`: 每页大小
   - 其他筛选参数根据具体接口而定

3. **数据验证**: 所有创建和更新接口都会进行数据验证，验证失败会返回400错误

4. **权限控制**: 系统基于RBAC模型进行权限控制，用户只能访问有权限的接口

5. **异常处理**: 系统使用全局异常处理器，统一处理各种异常情况

## 更新日志

### v2.0.0 (2024-01-01)
- 重构代码架构，分离DO和DTO类
- 移除try-catch结构，使用全局异常处理
- 优化API接口设计
- 完善接口文档

### v1.0.0 (2024-01-01)
- 初始版本发布
- 实现基础RBAC功能
