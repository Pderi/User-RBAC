# 用户权限管理系统 - 安装和运行指南

## 项目概述

这是一个完整的用户权限管理系统，采用前后端分离架构：
- **后端**: Spring Boot 3.2.0 + MyBatis-Plus + MySQL + Spring Security 6.x
- **前端**: Vue 3 + TypeScript + Element Plus

## ⚠️ 重要说明

**当前项目状态**: 项目已完成基础架构搭建和核心功能实现，但需要您自行配置数据库连接信息后才能正常启动。

**需要您完成的配置**:
1. 创建MySQL数据库 `rbac_system`
2. 更新 `src/main/resources/application.yml` 中的数据库连接信息
3. 执行数据库初始化脚本 `src/main/resources/sql/init.sql`

配置完成后，项目即可正常启动和运行。

## 环境要求

### 必需环境
- **Java 17+** (兼容Java 22) - 后端运行环境
- **MySQL 8.0+** - 数据库
- **Node.js 16+** - 前端运行环境
- **Maven 3.6+** - 后端构建工具

### 可选环境
- **IDEA/Eclipse** - Java开发IDE
- **VS Code** - 前端开发IDE

## 快速启动

### 方法一：使用启动脚本（推荐）

#### Windows用户
```bash
# 双击运行或在命令行执行
start.bat
```

#### Linux/Mac用户
```bash
# 给脚本执行权限
chmod +x start.sh
# 运行脚本
./start.sh
```

### 方法二：手动启动

#### 1. 数据库准备
```sql
-- 创建数据库
CREATE DATABASE rbac_system DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- 执行初始化脚本
mysql -u root -p rbac_system < src/main/resources/sql/init.sql
```

#### 2. 配置数据库连接
编辑 `src/main/resources/application.yml`：
```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/rbac_system?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true
    username: your_username  # 修改为你的数据库用户名
    password: your_password  # 修改为你的数据库密码
```

#### 3. 启动后端服务
```bash
# 在项目根目录执行
mvn spring-boot:run
```

#### 4. 启动前端服务
```bash
# 进入前端目录
cd frontend

# 安装依赖（首次运行）
npm install

# 启动开发服务器
npm run dev
```

## 访问系统

启动成功后，可以通过以下地址访问：

- **前端地址**: http://localhost:3000
- **后端API**: http://localhost:8080
- **默认账户**: 
  - 用户名: `admin`
  - 密码: `admin123`

## 项目结构

```
User-RBAC/
├── src/main/java/com/rbac/          # 后端源码
│   ├── RbacApplication.java         # 启动类
│   ├── common/                      # 公共类
│   ├── config/                      # 配置类
│   ├── controller/                  # 控制器
│   ├── dto/                         # 数据传输对象
│   ├── entity/                      # 实体类
│   ├── exception/                   # 异常处理
│   ├── mapper/                      # 数据访问层
│   ├── service/                     # 业务逻辑层
│   └── util/                        # 工具类
├── src/main/resources/              # 后端资源
│   ├── mapper/                     # MyBatis映射文件
│   ├── sql/                        # 数据库脚本
│   └── application.yml             # 配置文件
├── frontend/                       # 前端项目
│   ├── src/
│   │   ├── api/                    # API接口
│   │   ├── components/             # 组件
│   │   ├── layouts/                # 布局
│   │   ├── router/                 # 路由
│   │   ├── stores/                 # 状态管理
│   │   ├── styles/                 # 样式
│   │   ├── types/                  # 类型定义
│   │   └── views/                  # 页面
│   ├── package.json
│   └── vite.config.ts
├── start.bat                       # Windows启动脚本
├── start.sh                        # Linux/Mac启动脚本
├── pom.xml                         # Maven配置
└── README.md                       # 项目说明
```

## 功能特性

### 已实现功能
- ✅ 用户管理（增删改查）
- ✅ 角色管理（增删改查）
- ✅ 菜单管理（增删改查）
- ✅ 操作管理（增删改查）
- ✅ 权限管理（分配和检查）
- ✅ JWT认证授权
- ✅ 统一异常处理
- ✅ 统一响应封装
- ✅ 前端权限控制

### 核心功能说明

#### 1. 用户管理
- 用户列表查询（支持分页、搜索、筛选）
- 用户信息管理（新增、编辑、删除）
- 用户角色分配
- 密码重置

#### 2. 角色管理
- 角色列表管理
- 角色权限分配
- 角色信息维护

#### 3. 菜单管理
- 树形菜单结构
- 菜单权限控制
- 菜单操作关联

#### 4. 操作管理
- 系统操作定义
- 操作权限控制
- 操作与菜单关联

#### 5. 权限管理
- 基于RBAC的权限模型
- 细粒度权限控制
- 动态权限验证

## API接口

### 认证接口
- `POST /api/auth/login` - 用户登录
- `POST /api/auth/logout` - 用户登出
- `GET /api/auth/me` - 获取当前用户信息
- `PUT /api/auth/password` - 修改密码

### 用户管理接口
- `GET /api/users` - 获取用户列表
- `GET /api/users/{id}` - 获取用户详情
- `POST /api/users` - 创建用户
- `PUT /api/users/{id}` - 更新用户
- `DELETE /api/users/{id}` - 删除用户
- `PUT /api/users/{id}/reset-password` - 重置密码
- `PUT /api/users/{id}/roles` - 分配用户角色

### 角色管理接口
- `GET /api/roles` - 获取角色列表
- `GET /api/roles/all` - 获取所有角色
- `GET /api/roles/{id}` - 获取角色详情
- `POST /api/roles` - 创建角色
- `PUT /api/roles/{id}` - 更新角色
- `DELETE /api/roles/{id}` - 删除角色
- `PUT /api/roles/{id}/permissions` - 分配角色权限

### 菜单管理接口
- `GET /api/menus` - 获取菜单树
- `GET /api/menus/flat` - 获取所有菜单
- `GET /api/menus/{id}` - 获取菜单详情
- `POST /api/menus` - 创建菜单
- `PUT /api/menus/{id}` - 更新菜单
- `DELETE /api/menus/{id}` - 删除菜单

### 操作管理接口
- `GET /api/operations` - 获取操作列表
- `GET /api/operations/all` - 获取所有操作
- `GET /api/operations/{id}` - 获取操作详情
- `POST /api/operations` - 创建操作
- `PUT /api/operations/{id}` - 更新操作
- `DELETE /api/operations/{id}` - 删除操作

### 权限管理接口
- `GET /api/permissions/tree` - 获取权限树
- `GET /api/permissions/role/{roleId}` - 获取角色权限
- `GET /api/permissions/user/{userId}` - 获取用户权限
- `POST /api/permissions/role/{roleId}` - 分配角色权限
- `POST /api/permissions/user/{userId}/roles` - 分配用户角色
- `POST /api/permissions/check` - 检查权限

## 权限说明

### 权限格式
权限采用 `资源:操作` 的格式，例如：
- `user_management:query` - 用户管理查询权限
- `user_management:create` - 用户管理创建权限
- `user_management:update` - 用户管理更新权限
- `user_management:delete` - 用户管理删除权限

### 默认权限
系统初始化时会创建以下默认权限：
- 用户管理：查询、新增、修改、删除
- 角色管理：查询、新增、修改、删除
- 菜单管理：查询、新增、修改、删除
- 操作管理：查询、新增、修改、删除
- 权限管理：查询、分配

## 开发说明

### 后端开发
1. 实体类使用 `@TableName` 指定表名
2. 使用 `@TableField` 指定字段映射
3. 使用 `@TableLogic` 实现逻辑删除
4. 使用 `@FieldFill` 实现自动填充

### 前端开发
1. 使用 TypeScript 提供类型安全
2. 使用 Pinia 进行状态管理
3. 使用 Element Plus 组件库
4. 使用 Axios 进行HTTP请求

### 权限控制
前端通过 `hasPermission` 方法检查权限：
```typescript
// 检查单个权限
if (hasPermission('user_management:create')) {
  // 显示创建按钮
}

// 检查多个权限（全部拥有）
if (hasAllPermissions(['user_management:create', 'user_management:update'])) {
  // 显示操作按钮
}
```

## 常见问题

### 1. 后端启动失败
- 检查Java版本是否为17+（推荐Java 22）
- 检查MySQL是否启动
- 检查数据库连接配置是否正确
- 检查端口8080是否被占用
- 确保数据库已创建并执行了初始化脚本

### 2. 前端启动失败
- 检查Node.js版本是否为16+
- 检查是否已安装依赖：`npm install`
- 检查端口3000是否被占用

### 3. 数据库连接失败
- 检查MySQL服务是否启动
- 检查数据库用户名密码是否正确
- 检查数据库是否已创建

### 4. 权限验证失败
- 检查用户是否已登录
- 检查用户是否有所需权限
- 检查JWT token是否有效

## 部署说明

### 后端部署
1. 打包应用：
```bash
mvn clean package
```

2. 运行JAR文件：
```bash
java -jar target/user-rbac-system-1.0.0.jar
```

### 前端部署
1. 构建生产版本：
```bash
cd frontend
npm run build
```

2. 将 `dist` 目录部署到Web服务器

## 技术支持

如有问题或建议，请通过以下方式联系：
- 项目地址: https://github.com/your-username/user-rbac-system
- 邮箱: your-email@example.com

---

**注意**: 这是一个演示项目，生产环境使用前请进行充分的安全测试和配置优化。
