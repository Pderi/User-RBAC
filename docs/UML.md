## 用户权限管理系统（RBAC）UML 文档

本文件基于项目代码结构与业务文档，给出系统的核心 UML 视图：用例图、活动图、顺序图、包图、部署图。图示全部采用 **PlantUML**，便于在支持 PlantUML 的工具中统一渲染。

### 用例图

```plantuml
@startuml
left to right direction
actor actorUser as "用户"
actor actorAdmin as "管理员"

rectangle "用户权限管理系统" {
  usecase UC_Login as "登录"
  usecase UC_Logout as "登出"
  usecase UC_ViewDashboard as "查看仪表盘"
  usecase UC_BrowseMenus as "浏览菜单"
  usecase UC_AccessProtected as "访问受保护资源"

  usecase UC_UserCRUD as "管理用户\n(增/改/删/查)"
  usecase UC_RoleCRUD as "管理角色\n(增/改/删/查)"
  usecase UC_PermCRUD as "管理权限\n(增/改/删/查)"
  usecase UC_MenuCRUD as "管理菜单\n(增/改/删/查)"
  usecase UC_AssignRole as "为用户分配/移除角色"
  usecase UC_AssignPerm as "为角色分配/移除权限"
}

actorUser --> UC_Login
actorUser --> UC_ViewDashboard
actorUser --> UC_BrowseMenus
actorUser --> UC_AccessProtected
actorUser --> UC_Logout

actorAdmin --> UC_UserCRUD
actorAdmin --> UC_RoleCRUD
actorAdmin --> UC_PermCRUD
actorAdmin --> UC_MenuCRUD
actorAdmin --> UC_AssignRole
actorAdmin --> UC_AssignPerm
actorAdmin -- actorUser
@enduml
```

### 活动图（登录与权限校验）

```plantuml
@startuml
start
:输入用户名/密码;
while (格式校验通过?) is (否)
  :提示格式错误;
  :重新输入用户名/密码;
endwhile (是)
:调用 AuthController/login;
if (认证成功?) then (否)
  :返回 401/错误信息;
  stop
else (是)
  :签发 JWT;
  :前端存储 Token;
  :访问受保护接口;
  :JwtAuthenticationFilter 解析/校验 Token;
  if (Token 有效?) then (否)
    :返回 401 未认证;
  else (是)
    :PermissionService 或 @PreAuthorize 校验权限;
    if (有权限?) then (否)
      :返回 403 无权限;
    else (是)
      :执行业务逻辑;
      :返回结果;
    endif
  endif
endif
stop
@enduml
```

### 活动图（用户管理 CRUD）

```plantuml
@startuml
start
:管理员进入用户管理页;
if (操作类型=查询?) then (是)
  :输入筛选条件/分页;
  :调用 UserController.list;
  :展示用户列表;
  stop
else (否)
  if (操作类型=新增?) then (是)
    :填写用户信息;
    :调用 UserController.create;
    if (成功?) then (否)
      :提示失败原因;
      :返回列表页;
      stop
    else (是)
      :刷新列表;
      stop
    endif
  else (否)
    if (操作类型=编辑?) then (是)
      :选择用户并修改;
      :调用 UserController.update;
      if (成功?) then (否)
        :提示失败原因;
        :返回编辑界面;
        stop
      else (是)
        :刷新列表;
        stop
      endif
    else (删除)
      :选择用户;
      :确认删除;
      :调用 UserController.delete;
      if (成功?) then (否)
        :提示失败原因;
      else (是)
        :刷新列表;
      endif
      stop
    endif
  endif
endif
@enduml
```

### 顺序图（登录流程）

```plantuml
@startuml
actor B as 浏览器
participant FE as 前端应用
participant BE as "AuthController"
participant US as "UserService"
database DB as 数据库
participant JWT as JwtUtil

B -> FE: 输入用户名/密码
FE -> BE: POST /api/auth/login
BE -> US: 校验凭证
US -> DB: 查询用户/密码
DB --> US: 用户记录
US --> BE: 校验结果
alt 登录成功
  BE -> JWT: 生成 JWT
  JWT --> BE: token
  BE --> FE: 200 + token
  FE --> B: 存储 token / 跳转
else 登录失败
  BE --> FE: 401/错误信息
  FE --> B: 显示错误
end
@enduml
```

### 顺序图（访问受保护接口与权限校验）

```plantuml
@startuml
actor B as 浏览器
participant FE as 前端应用
participant F as "JwtAuthenticationFilter"
participant BE as "受保护控制器"
participant PS as "PermissionService"

B -> FE: 发起业务请求
FE -> F: 请求 API (Bearer token)
F -> F: 解析/验证 token
alt token 无效
  F --> FE: 401 未认证
else token 有效
  F -> BE: 放行并写入 SecurityContext
  BE -> PS: 校验权限
  alt 无权限
    PS --> BE: 拒绝
    BE --> FE: 403 无权限
  else 有权限
    PS --> BE: 允许
    BE --> FE: 200 + 数据
  end
end
@enduml
```

### 顺序图（为用户分配角色）

```plantuml
@startuml
participant FE as 前端应用
participant RC as RoleController
participant US as UserService
participant RS as RoleService
database DB as 数据库

FE -> RC: POST /api/roles/assign
RC -> US: 校验用户
US -> DB: 查询用户
DB --> US: 用户存在
RC -> RS: 分配角色
RS -> DB: 更新 user_role 关联
DB --> RS: OK
RS --> RC: OK
RC --> FE: 200 分配成功
@enduml
```

### 包图

```plantuml
@startuml
left to right direction
package "com.rbac.controller" as controller
package "com.rbac.service" as service
package "com.rbac.service.impl" as service_impl
package "com.rbac.mapper" as mapper
package "com.rbac.dto" as dto
package "com.rbac.vo" as vo
package "com.rbac.domain" as domain
package "com.rbac.util" as util
package "com.rbac.filter" as filter
package "com.rbac.config" as config
package "com.rbac.common" as common

controller --> service
service --> service_impl
service -- mapper
controller -- dto
controller -- vo
mapper -- domain
controller -- util
service -- util
filter -- util
config -- filter
controller -- common

package "frontend" {
  package "views" as fe_views
  package "api" as fe_api
  package "stores" as fe_stores
  package "router" as fe_router
  package "types" as fe_types

  fe_views --> fe_api
  fe_views --> fe_stores
  fe_views --> fe_router
  fe_api --> fe_types
}
@enduml
```

### 部署图

```plantuml
@startuml
node Browser
node FEApp as "前端静态资源\n(Vite/浏览器)"
node SpringBoot as "后端服务\n(Spring Boot)"
database MySQL
artifact Secrets as "JWT 密钥/配置"

Browser --> FEApp
FEApp --> SpringBoot
SpringBoot --> MySQL
SpringBoot ..> Secrets
@enduml
```

### 类图（核心领域模型）

```plantuml
@startuml
class User <<entity>> {
  +Long id
  +String username
  +String passwordHash
  +String nickname
  +Boolean enabled
  +Date createdAt
}

class Role <<entity>> {
  +Long id
  +String code
  +String name
  +String description
}

class Permission <<entity>> {
  +Long id
  +String code
  +String name
  +String resource
  +String action
}

class Menu <<entity>> {
  +Long id
  +String name
  +String path
  +String component
  +Long parentId
  +Integer sort
}

User "*" -- "*" Role : user_role
Role "*" -- "*" Permission : role_permission
Role "*" -- "*" Menu : role_menu
Menu "1" -- "*" Menu : parent-child
@enduml
```

### 类图（MVC 与服务分层）

```plantuml
@startuml
class AuthController
class UserController
class RoleController
class PermissionController
class MenuController

interface UserService
interface RoleService
interface PermissionService
interface MenuService

class UserServiceImpl
class RoleServiceImpl
class PermissionServiceImpl
class MenuServiceImpl

class UserMapper
class RoleMapper
class PermissionMapper
class MenuMapper

class JwtAuthenticationFilter
class JwtUtil
class SecurityConfig
class BeanConverter

AuthController --> UserService
UserController --> UserService
RoleController --> RoleService
PermissionController --> PermissionService
MenuController --> MenuService

UserService <|.. UserServiceImpl
RoleService <|.. RoleServiceImpl
PermissionService <|.. PermissionServiceImpl
MenuService <|.. MenuServiceImpl

UserServiceImpl --> UserMapper
RoleServiceImpl --> RoleMapper
PermissionServiceImpl --> PermissionMapper
MenuServiceImpl --> MenuMapper

BeanConverter ..> UserMapper
JwtAuthenticationFilter ..> JwtUtil
SecurityConfig ..> JwtAuthenticationFilter
@enduml
```

### 说明

- 图中对象名称与职责对应代码目录：`src/main/java/com/rbac/*` 与前端 `frontend/src/*`。
- 权限模型基于用户-角色-权限关联与菜单路由控制；后端通过 `JwtAuthenticationFilter` 完成认证拦截，`@PreAuthorize`/`PermissionService` 进行授权判定。
- 可依据具体业务进一步细化用例与顺序图（例如分页查询、菜单懒加载、权限同步等）。


