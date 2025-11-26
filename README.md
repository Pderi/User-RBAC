# 用户权限管理系统 (User RBAC System)

基于Spring Boot 2.7.0 + Vue 3 + TypeScript的用户权限管理系统，采用RBAC（基于角色的访问控制）模型。

## ✨ 项目特色

- 🚀 **现代化技术栈**: Spring Boot 2.7.0 + Vue 3 + TypeScript
- 🔐 **完整权限体系**: 用户-角色-权限三级权限管理
- 🎨 **优雅代码设计**: DO/VO分离，统一异常处理，减少try-catch
- 📚 **完善文档**: API文档 + 业务流程文档 + 部署指南
- 🛡️ **安全可靠**: JWT认证 + Spring Security + 密码加密
- 📱 **响应式设计**: 支持多设备访问，现代化UI界面

## 🎯 核心功能

### 权限管理
- ✅ 用户管理（增删改查、角色分配、密码重置）
- ✅ 角色管理（增删改查、权限分配）
- ✅ 菜单管理（树形结构、权限控制）
- ✅ 操作管理（细粒度权限控制）
- ✅ 权限验证（接口级、页面级、按钮级）

### 系统功能
- ✅ JWT认证授权
- ✅ 统一异常处理
- ✅ 分页查询
- ✅ 数据校验
- ✅ 日志记录
- ✅ 响应式设计

## 🚀 技术栈

## 功能特性

### 核心功能
- ✅ 用户管理（增删改查）
- ✅ 角色管理（增删改查）
- ✅ 功能菜单管理（增删改查）
- ✅ 操作管理（增删改查）
- ✅ 菜单-操作关联
- ✅ 角色-权限分配
- ✅ 用户-角色分配
- ✅ 权限验证中间件
- ✅ 统一异常处理
- ✅ 统一响应封装

### 技术特性
- 🔐 JWT认证授权
- 🛡️ Spring Security安全框架
- 📊 MyBatis-Plus数据访问
- 🎨 Vue 3 + TypeScript前端
- 🎯 Element Plus UI组件
- 📱 响应式设计
- 🔄 RESTful API设计
- 📝 统一异常处理

## 技术栈

### 后端技术
- **Java 17+** (兼容Java 22)
- **Spring Boot 3.2.0**
- **Spring Security 6.x** - 安全框架
- **MyBatis-Plus 3.5.3.1** - ORM框架
- **MySQL 8.0+** - 数据库
- **JWT 0.12.3** - 身份认证
- **Hutool 5.8.22** - 工具类库
- **Lombok** - 代码简化

### 前端技术
- **Vue 3** - 前端框架
- **TypeScript** - 类型支持
- **Element Plus** - UI组件库
- **Vue Router** - 路由管理
- **Pinia** - 状态管理
- **Axios** - HTTP客户端
- **Vite** - 构建工具

## 项目结构

```
User-RBAC/
├── src/main/java/com/rbac/          # 后端源码
│   ├── RbacApplication.java         # 启动类
│   ├── common/                      # 公共类
│   │   ├── Result.java             # 统一响应封装
│   │   └── PageResult.java         # 分页结果封装
│   ├── config/                      # 配置类
│   │   └── SecurityConfig.java     # 安全配置
│   ├── controller/                  # 控制器
│   │   ├── AuthController.java     # 认证控制器
│   │   └── UserController.java     # 用户控制器
│   ├── dto/                         # 数据传输对象
│   ├── entity/                      # 实体类
│   ├── exception/                   # 异常处理
│   ├── mapper/                      # 数据访问层
│   ├── service/                     # 业务逻辑层
│   └── util/                        # 工具类
├── src/main/resources/              # 资源文件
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
├── pom.xml                         # Maven配置
└── README.md                       # 项目说明
```

## 快速开始

### 环境要求
- JDK 17+ (推荐Java 22)
- MySQL 8.0+
- Node.js 16+
- Maven 3.6+

### 数据库配置
1. 创建数据库：
```sql
CREATE DATABASE rbac_system DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

2. 执行初始化脚本：
```bash
mysql -u root -p rbac_system < src/main/resources/sql/init.sql
```

### 后端启动
1. 修改数据库配置 `src/main/resources/application.yml`：
```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/rbac_system?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true
    username: your_username
    password: your_password
```

2. 启动后端服务：
```bash
mvn spring-boot:run
```

后端服务将在 `http://localhost:8080` 启动

### 前端启动
1. 进入前端目录：
```bash
cd frontend
```

2. 安装依赖：
```bash
npm install
```

3. 启动开发服务器：
```bash
npm run dev
```

前端应用将在 `http://localhost:3000` 启动

## 默认账户

系统初始化后会创建默认管理员账户：
- **用户名**: admin
- **密码**: admin123
- **邮箱**: admin@example.com

## 📚 文档说明

### 完整文档
- 📖 [API接口文档](API_DOCUMENTATION.md) - 详细的API接口说明
- 🔄 [业务流程文档](BUSINESS_PROCESS_DOCUMENTATION.md) - 完整的业务流程和架构说明
- 🚀 [快速开始指南](#快速开始) - 项目启动和配置说明

### 核心接口概览

#### 认证接口
- `POST /api/auth/login` - 用户登录
- `POST /api/auth/logout` - 用户登出

#### 用户管理接口
- `GET /api/users` - 分页查询用户列表
- `GET /api/users/{id}` - 获取用户详情
- `POST /api/users` - 创建用户
- `PUT /api/users/{id}` - 更新用户
- `DELETE /api/users/{id}` - 删除用户
- `PUT /api/users/{id}/reset-password` - 重置密码
- `PUT /api/users/{id}/roles` - 分配用户角色

#### 角色管理接口
- `GET /api/roles/page` - 分页查询角色列表
- `GET /api/roles/all` - 获取所有角色
- `GET /api/roles/{id}` - 获取角色详情
- `POST /api/roles` - 创建角色
- `PUT /api/roles/{id}` - 更新角色
- `DELETE /api/roles/{id}` - 删除角色
- `PUT /api/roles/{id}/permissions` - 分配角色权限

#### 菜单管理接口
- `GET /api/menus/page` - 分页查询菜单列表
- `GET /api/menus` - 获取菜单树
- `GET /api/menus/{id}` - 获取菜单详情
- `POST /api/menus` - 创建菜单
- `PUT /api/menus/{id}` - 更新菜单
- `DELETE /api/menus/{id}` - 删除菜单

#### 权限管理接口
- `GET /api/permissions/page` - 分页查询权限列表
- `GET /api/permissions/tree` - 获取权限树
- `POST /api/permissions/role/{roleId}` - 分配角色权限
- `POST /api/permissions/check` - 检查用户权限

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

## 贡献指南

1. Fork 项目
2. 创建特性分支 (`git checkout -b feature/AmazingFeature`)
3. 提交更改 (`git commit -m 'Add some AmazingFeature'`)
4. 推送到分支 (`git push origin feature/AmazingFeature`)
5. 打开 Pull Request

## 许可证

本项目采用 MIT 许可证 - 查看 [LICENSE](LICENSE) 文件了解详情

## 联系方式

如有问题或建议，请通过以下方式联系：
- 邮箱: your-email@example.com
- 项目地址: https://github.com/your-username/user-rbac-system

---

**注意**: 这是一个演示项目，生产环境使用前请进行充分的安全测试和配置优化。
