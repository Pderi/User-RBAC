# User RBAC System 业务流程文档

## 系统概述

用户角色权限管理系统（User RBAC System）是一个基于Spring Boot + Vue3的现代化权限管理系统，采用简化的RBAC（Role-Based Access Control）模型，提供用户管理、角色管理、菜单管理、权限管理四大核心功能模块。

## 设计理念

本系统采用**简化的RBAC设计**，将传统的"菜单+操作+权限"三层结构简化为"菜单+权限"两层结构，使权限管理更加直观和易用。

### 简化前后对比

| 传统RBAC | 简化RBAC |
|----------|----------|
| 菜单管理 + 操作管理 + 权限管理 | 菜单管理 + 权限管理 |
| 复杂的多表关联 | 直接关联 |
| 权限代码：菜单:操作 | 权限代码：菜单:操作类型 |
| 需要维护操作表 | 操作类型固定枚举 |

## 技术架构

### 后端技术栈
- **框架**: Spring Boot 2.7.0
- **安全**: Spring Security 5.7.11
- **数据库**: MySQL 8.0
- **ORM**: MyBatis Plus 3.5.2
- **认证**: JWT (JSON Web Token)
- **构建工具**: Maven 3.8.6
- **Java版本**: JDK 11+

### 前端技术栈
- **框架**: Vue 3.3.0
- **构建工具**: Vite 4.4.0
- **UI组件**: Element Plus 2.3.0
- **状态管理**: Pinia 2.1.0
- **路由**: Vue Router 4.2.0
- **HTTP客户端**: Axios 1.4.0
- **TypeScript**: 5.1.0

## 核心业务流程

### 1. 用户认证流程

```mermaid
sequenceDiagram
    participant U as 用户
    participant F as 前端
    participant B as 后端
    participant D as 数据库

    U->>F: 输入用户名密码
    F->>B: POST /api/auth/login
    B->>D: 验证用户凭据
    D-->>B: 返回用户信息
    B->>B: 生成JWT Token
    B-->>F: 返回Token和用户信息
    F->>F: 存储Token到localStorage
    F-->>U: 跳转到主页面
```

**详细步骤**:
1. 用户在前端登录页面输入用户名和密码
2. 前端将登录信息发送到后端认证接口
3. 后端验证用户凭据（用户名、密码）
4. 验证成功后，后端生成JWT Token
5. 后端返回Token和用户基本信息给前端
6. 前端将Token存储到localStorage中
7. 前端跳转到系统主页面

### 2. 权限验证流程

```mermaid
sequenceDiagram
    participant U as 用户
    participant F as 前端
    participant B as 后端
    participant S as Spring Security
    participant D as 数据库

    U->>F: 访问受保护资源
    F->>B: 请求API（携带Token）
    B->>S: JWT认证过滤器
    S->>S: 验证Token有效性
    S->>D: 查询用户权限
    D-->>S: 返回权限信息
    S->>S: 检查权限匹配
    alt 有权限
        S-->>B: 允许访问
        B-->>F: 返回数据
        F-->>U: 显示内容
    else 无权限
        S-->>B: 拒绝访问
        B-->>F: 返回403错误
        F-->>U: 显示无权限提示
    end
```

**详细步骤**:
1. 用户访问需要权限的页面或功能
2. 前端在请求头中携带JWT Token
3. 后端JWT认证过滤器验证Token有效性
4. 从Token中提取用户信息
5. 查询用户的所有角色和权限
6. 检查当前请求的资源是否在用户权限范围内
7. 根据权限检查结果允许或拒绝访问

### 3. 用户管理流程

```mermaid
flowchart TD
    A[管理员登录] --> B[进入用户管理页面]
    B --> C{选择操作}
    C -->|查看用户| D[分页查询用户列表]
    C -->|添加用户| E[填写用户信息表单]
    C -->|编辑用户| F[选择用户并编辑]
    C -->|删除用户| G[确认删除操作]
    C -->|分配角色| H[选择用户和角色]
    
    D --> I[显示用户列表]
    E --> J[验证表单数据]
    F --> K[加载用户信息到表单]
    G --> L[确认删除对话框]
    H --> M[选择角色列表]
    
    J --> N{验证通过?}
    N -->|是| O[调用创建用户API]
    N -->|否| P[显示验证错误]
    
    K --> Q[调用更新用户API]
    L --> R[调用删除用户API]
    M --> S[调用分配角色API]
    
    O --> T[刷新用户列表]
    Q --> T
    R --> T
    S --> T
    T --> I
```

### 4. 角色权限分配流程（简化版）

```mermaid
flowchart TD
    A[管理员进入角色管理] --> B[选择角色]
    B --> C[点击权限分配]
    C --> D[加载权限列表]
    D --> E[按菜单分组显示权限]
    E --> F[管理员勾选权限]
    F --> G[点击保存]
    G --> H[验证权限数据]
    H --> I{验证通过?}
    I -->|是| J[调用分配权限API]
    I -->|否| K[显示错误信息]
    J --> L[更新角色权限关系]
    L --> M[刷新权限列表]
    M --> N[显示分配结果]
    K --> E
```

**简化后的优势**：
- 权限列表更直观，按菜单分组
- 操作类型用标签显示，颜色区分
- 减少了复杂的树形结构
- 权限创建更简单

### 5. 菜单权限控制流程

```mermaid
sequenceDiagram
    participant U as 用户
    participant F as 前端
    participant B as 后端
    participant D as 数据库

    U->>F: 访问系统
    F->>B: 获取用户菜单权限
    B->>D: 查询用户角色和权限
    D-->>B: 返回权限数据
    B->>B: 构建菜单树结构
    B-->>F: 返回菜单数据
    F->>F: 根据权限渲染菜单
    F-->>U: 显示有权限的菜单项
```

## 数据模型关系

### 核心实体关系图（简化版）

```mermaid
erDiagram
    USER ||--o{ USER_ROLE : "用户角色关联"
    ROLE ||--o{ USER_ROLE : "角色用户关联"
    ROLE ||--o{ ROLE_PERMISSION : "角色权限关联"
    PERMISSION ||--o{ ROLE_PERMISSION : "权限角色关联"
    MENU ||--o{ PERMISSION : "菜单权限关联"
    
    USER {
        bigint id PK
        varchar username
        varchar password
        varchar real_name
        varchar email
        varchar phone
        varchar status
        datetime created_at
        datetime updated_at
        tinyint deleted
    }
    
    ROLE {
        bigint id PK
        varchar role_name
        varchar role_code
        text description
        varchar status
        datetime created_at
        datetime updated_at
        tinyint deleted
    }
    
    MENU {
        bigint id PK
        varchar menu_name
        varchar menu_code
        bigint parent_id
        varchar menu_type
        varchar path
        varchar icon
        int sort_order
        varchar status
        datetime created_at
        datetime updated_at
        tinyint deleted
    }
    
    PERMISSION {
        bigint id PK
        varchar permission_name
        varchar permission_code
        bigint menu_id FK
        varchar operation_type
        text description
        varchar status
        datetime created_at
        datetime updated_at
        tinyint deleted
    }
    
    USER_ROLE {
        bigint user_id FK
        bigint role_id FK
        datetime created_at
    }
    
    ROLE_PERMISSION {
        bigint role_id FK
        bigint permission_id FK
        datetime created_at
    }
```

### 权限设计说明

#### 操作类型枚举
```sql
operation_type ENUM('query', 'create', 'update', 'delete', 'export', 'print')
```

#### 权限代码格式
```
格式：菜单代码:操作类型
示例：
- user_management:query    (用户管理-查询)
- user_management:create   (用户管理-创建)
- user_management:update   (用户管理-更新)
- user_management:delete   (用户管理-删除)
- role_management:query    (角色管理-查询)
- menu_management:create   (菜单管理-创建)
```

## 权限控制策略

### 1. 菜单级权限控制
- 根据用户角色动态生成菜单
- 只显示用户有权限访问的菜单项
- 支持多级菜单结构

### 2. 按钮级权限控制
- 在页面按钮上添加权限验证
- 根据用户权限显示或隐藏操作按钮
- 支持细粒度的操作权限控制

### 3. 接口级权限控制
- 每个API接口都有对应的权限要求
- 通过Spring Security进行权限验证
- 支持方法级别的权限注解

### 4. 数据级权限控制
- 根据用户角色过滤数据
- 支持行级数据权限控制
- 可扩展字段级权限控制

## 系统特性

### 1. 安全性
- JWT Token认证，支持无状态认证
- 密码加密存储（BCrypt）
- 接口权限验证
- XSS和CSRF防护

### 2. 可扩展性
- 模块化设计，易于扩展
- 支持自定义权限类型
- 灵活的菜单配置
- 可插拔的认证方式

### 3. 用户体验
- 响应式设计，支持多设备
- 实时权限验证反馈
- 友好的错误提示
- 直观的权限管理界面

### 4. 性能优化
- 分页查询减少数据传输
- 缓存用户权限信息
- 数据库查询优化
- 前端组件懒加载

## 部署架构

### 开发环境
```
前端开发服务器 (Vite Dev Server) :3000
    ↓
后端开发服务器 (Spring Boot) :8080
    ↓
MySQL数据库 :3306
```

### 生产环境
```
Nginx (负载均衡/静态资源)
    ↓
Spring Boot应用集群
    ↓
MySQL主从集群
```

## 监控和日志

### 1. 应用监控
- Spring Boot Actuator健康检查
- JVM性能监控
- 数据库连接池监控
- API响应时间监控

### 2. 日志管理
- 用户操作日志记录
- 系统异常日志
- 安全事件日志
- 性能分析日志

### 3. 告警机制
- 系统异常告警
- 性能指标告警
- 安全事件告警
- 数据库连接告警

## 扩展功能

### 1. 多租户支持
- 支持多租户数据隔离
- 租户级别的权限管理
- 租户配置管理

### 2. 审计功能
- 用户操作审计
- 数据变更审计
- 权限变更审计
- 审计报告生成

### 3. 工作流集成
- 审批流程集成
- 权限申请流程
- 角色变更流程
- 通知机制

## 最佳实践

### 1. 权限设计原则
- 最小权限原则
- 职责分离原则
- 权限继承原则
- 定期权限审查

### 2. 安全建议
- 定期更新密码策略
- 启用登录失败锁定
- 定期备份权限数据
- 监控异常登录行为

### 3. 性能优化
- 合理使用缓存
- 优化数据库查询
- 减少不必要的权限检查
- 定期清理过期数据

## 故障排查

### 1. 常见问题
- Token过期处理
- 权限验证失败
- 数据库连接问题
- 前端路由权限问题

### 2. 调试方法
- 查看应用日志
- 检查数据库连接
- 验证Token有效性
- 测试API接口

### 3. 恢复策略
- 数据库备份恢复
- 配置文件恢复
- 权限数据重建
- 系统重启策略
