# 鉴权流程说明（详细版）

本文档从“用户输入账号”开始，按时间顺序描述完整的认证与鉴权链路，并在每一步注明核心类、方法及注意事项。阅读完可理解系统是如何把“账号 + 密码”转化为“能否访问某个 API”的。

---

## 1. 登录阶段

### 1.1 接口入口
- **URL**：`POST /api/auth/login`
- **控制器**：`AuthController#login`
- **数据模型**：`LoginRequest`（包含 `username` / `password`）

### 1.2 服务逻辑
- **实现类**：`UserServiceImpl#login`
- **关键步骤**：
  1. 根据用户名查询 `UserDO`，只允许 `status = active` 的用户登录。
  2. 使用 `BCryptPasswordEncoder` 校验密码（注入自 `SecurityConfig#passwordEncoder`）。
  3. 如果数据库里仍是历史遗留的明文密码：
     - 登录校验通过后自动将其加密并更新数据库，后续即使用加密密码。
  4. 调用 `JwtUtil.generateToken(userId, username)` 生成 JWT，token 中包含 `userId`、`username`、签发/过期时间等信息。
  5. 返回结果示例：
     ```json
     {
       "token": "Bearer eyJ0eXAiOiJKV1QiLCJhbGciOiJIUzUxMiJ9..."
     }
     ```

### 1.3 密码加密策略
- **加密**：`BCryptPasswordEncoder.encode(plainText)`
- **校验**：`passwordEncoder.matches(raw, encoded)`
- **兼容**：`matchesPassword(raw, stored)` 中自动判断存量是否已经加密，未加密则走明文比较并升级。

---

## 2. 请求进入网关/后台

### 2.1 JWT 过滤器
- **类**：`JwtAuthenticationFilter`（`OncePerRequestFilter`）
- **挂载**：`SecurityConfig.filterChain` 中通过 `.addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)`

### 2.2 过滤逻辑
1. **判断是否公共路径**：登录、登出、健康检查、Swagger 文档等直接放行。
2. **提取 token**：从 `Authorization` 头获取 `Bearer xxx`；若无或格式不对则不做认证。
3. **解析 token**：
   - `jwtUtil.getUsernameFromToken(token)`
   - `jwtUtil.getUserIdFromToken(token)`
4. **校验 token**：`jwtUtil.validateToken(token, username)` 会检查签名与过期时间。
5. **加载用户信息**：
   - 通过 `userService.getUserById(userId)` 获取用户详情，若状态不是 `active` 则视为无效。
   - 通过 `userService.getUserPermissions(userId)` 查询权限（`menu_code:operation_code` 形式）。
   - 封装成 `AuthenticatedUser`（自定义对象，避免在上下文中只存字符串）。
6. **注入 SecurityContext**：
   - 将权限列表映射为 `SimpleGrantedAuthority`。
   - 构造 `UsernamePasswordAuthenticationToken(principal, null, authorities)`。
   - 设置 `SecurityContextHolder.getContext().setAuthentication(...)`，之后整个请求都能访问当前用户信息。

### 2.3 失败处理
- 解析/验证失败会记录日志但不会抛异常，接口最终会因为“未认证”或“权限不足”而返回 401 / 403，由 Spring Security 统一处理。

---

## 3. 控制器层鉴权

### 3.1 方法级启用
- `SecurityConfig` 上的 `@EnableGlobalMethodSecurity(prePostEnabled = true)` 允许使用 `@PreAuthorize` 等注解。

### 3.2 权限声明示例
```java
@PreAuthorize("hasAuthority('user_management:query')")
@GetMapping("/api/users")
public Result<PageResult<UserDTO>> getUserPage(...) { ... }
```

### 3.3 执行时机
1. Spring Security 在调用控制器方法前，根据 `SecurityContext` 中的 `GrantedAuthority` 判断是否具备注解所列权限。
2. 如果不满足，直接抛出 `AccessDeniedException`，全局异常处理会返回带 403 的 JSON。

### 3.4 当前覆盖情况
- 用户、角色、菜单、权限四大模块已按增删改查分别绑定对应权限编码，如：
  - `user_management:query/update/create/delete`
  - `role_management:*`
  - `menu_management:*`
  - `permission_management:*`
- 其他需要“只要登录即可”的接口用 `@PreAuthorize("isAuthenticated()")`。

---

## 4. 权限模型与来源

### 4.1 权限编码
- 格式：`<menu_code>:<operation_code>`
- 示例：
  - `user_management:query`
  - `menu_management:create`
  - `permission_management:delete`

### 4.2 数据查询
- `UserMapper.selectUserPermissions(userId)` 通过用户角色关联表/权限表拼装所有权限编码。
- `UserService#getUserPermissions` 直接透传 Mapper 结果。
- 业务层若需要临时判断，可调用 `UserService#hasPermission(userId, menuCode, operationCode)`。

### 4.3 `GET /api/auth/me`
- 通过 `SecurityContext` 获取 `AuthenticatedUser`。
- 查询最新 `UserDTO`、角色列表、权限列表，一并返回前端用于菜单/按钮可见性控制。

---

## 5. 角色/权限变更后的生效

### 5.1 现状
- JWT 无状态，服务端不会存储 token，因此用户角色或权限被修改后，已发放的 token 仍然有效，直到：
  1. 用户手动登出；
  2. token 过期；
  3. 后续实现中主动加入黑名单机制。

### 5.2 建议
- **权限缓存**：可在 `UserService#getUserPermissions` 外增加缓存层，角色变动时清除指定用户缓存。
- **token 失效**：实现黑名单或刷新机制，参照：
  - 登录时保存 token 到 Redis；
  - 登出或角色变动时将 token 标记为无效；
  - 过滤器读取时先校验黑名单。
- **更细粒度判定**：若需要数据级别（行/列）控制，可实现 `PermissionEvaluator` 或自定义 `AccessDecisionVoter`。

---

## 6. 端到端验证参考

1. **登录**：使用合法账号/密码，确认返回的 token 可用于后续请求。
2. **认证接口**：调用 `GET /api/auth/me`，验证能正确返回用户信息、角色、权限。
3. **鉴权接口**：调用一个带 `@PreAuthorize` 的接口，如 `GET /api/users`，在权限不足时应返回 403。
4. **权限变更**：修改用户角色或手动移除某权限，再次调用接口验证是否按预期限制访问。

---

## 7. 类与文件索引

| 模块             | 主要文件/类                                                                 |
| ---------------- | ---------------------------------------------------------------------------- |
| 登录/密码        | `AuthController`, `UserServiceImpl`, `PasswordEncoder`, `JwtUtil`             |
| JWT 过滤         | `JwtAuthenticationFilter`, `AuthenticatedUser`, `SecurityConfig`             |
| 控制器鉴权       | `@PreAuthorize`（各控制器：用户/角色/菜单/权限）                              |
| 数据访问         | `UserMapper.selectUserPermissions`, `UserService#getUserPermissions`         |
| 扩展文档         | 本文件 `docs/AUTHORIZATION_FLOW.md`                                          |

---

如需进一步扩展（例如 OAuth2、单点登录、审计日志等），可在此链路基础上逐步叠加。欢迎在需求明确后继续沟通。

