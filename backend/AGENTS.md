# AGENTS.md — Java HRMS

> 本文件是所有 AI / 自动化代理进入本仓库的唯一红线清单。
> 这里只写「必须」和「禁止」。**东西在哪、请求怎么走**看 `ARCHITECTURE.md»；**怎么跑**看 `README.md»。
> 本仓库是 `go-hrms» 的 Java 对等实现，**行为以 go 版为准**，契约不自行发明。

## 0. 这个项目是什么

Spring Boot 3 + MyBatis-Plus + MySQL 的人力资源管理系统。多分公司**分库**（每个分公司一个库），Cookie 鉴权，服务端渲染页面。目标是与 `go-hrms» 的 8 个业务模块逐一对齐。

## 1. 跑起来

```bash
mvn -q -DskipTests compile        # 编译
mvn spring-boot:run               # 起服务，端口 8081
curl http://localhost:8081/ping   # {"status":2000,"msg":"pong"}
pwsh scripts/check.ps1            # 护栏
```

## 2. 绝对红线

### 2.1 应答码是跨端契约，不许自创 ⚙

| 业务码 | 常量 | 含义 |
| --- | --- | --- |
| `2000» | `ResultCode.SUCCESS» | 成功 |
| `2001» | `ResultCode.LOGIN_FAIL» | 登录校验失败 |
| `5000» | `ResultCode.QUERY_FAIL» | 查询失败 |
| `5001» | `ResultCode.BIND_FAIL» | 参数绑定失败 |
| `5002» | `ResultCode.BIZ_FAIL» | 业务处理失败 |

- **JSON 里的 `status» 是业务码，不是 HTTP 状态码。** 除鉴权失败用 HTTP 401，其余业务失败一律 **HTTP 200 + 500x**。
- go 版的前端页面按 `status == 2000» 判定成功，本仓库要复用同一套页面，所以这几个数字一个都不能动。
- 禁止在 controller 里手写 `"status"» 字符串或裸数字；一律用 `ApiResult» 的静态方法。⚙

### 2.2 分层边界 ⚙

| 层 | 只做 | 禁止 |
| --- | --- | --- |
| `controller» | 接参、调 service、返回 `ApiResult» | import `mapper»、写业务、写 SQL、try/catch 包业务 |
| `service» | 业务、事务、分页 | 碰 `HttpServletRequest»、拼响应体 |
| `mapper» | 数据访问 | 业务判断、返回 `ApiResult» |
| `entity» | 表映射 | 业务逻辑 |
| `dto» | 入参/出参结构 | 直接当实体落库 |

**controller 里出现 `com.hrms.mapper» 的 import 会被脚本拦下。**

### 2.3 多租户：只能通过 `TenantContext» 拿分公司 ⚙

- 由 `TenantFilter» 从 cookie `user_cookie»（格式 `角色_工号_分公司ID_姓名(base64)»）写入。
- `DynamicDataSource» 按 `hrms_<分公司ID>» 路由；库名只在这两处拼。
- **禁止**自己 `new» 数据源、自己拼库名、自己读 cookie。
- 事务里也要用当前线程的数据源，不要跨租户复用连接。
- **未登录一律 401**：没有 `user_cookie` 或分公司不存在时，除 `/account/login`、`/account/quit`、`/ping`、`/company/query` 外全部返回 HTTP 401。
  不要写成「解析失败也放行」——那会落到默认库，等于未登录能读数据（这个坑已经踩过一次）。

### 2.4 DTO 与命名 ⚙

- DTO 一律放 `dto» 包，成套命名 `XxxCreateDTO» / `XxxEditDTO»（与 go 版同名）。
- 实体放 `entity»，类名与表名一一对应。
- 类名后缀即归属：`*Controller» 在 `controller»，`*Service» 在 `service»，`*Mapper» 在 `mapper»。⚙

### 2.5 依赖注入与异常

- 只用**构造器注入**；**禁止 `@Autowired» 字段注入**。⚙
- 业务失败抛 `BizException»，由 `GlobalExceptionHandler» 统一转 5002；不要在 controller 里写 try/catch。⚙
- 参数校验失败由框架抛，统一转 5001。

### 2.6 分页

- 参数 `page» / `limit»，与 go 版同名。
- **不传 `page» 表示查全量**——这是 go 版的有意设计（`AcceptPage» 返回 `-1,-1»），不要「修正」成默认第 1 页。

### 2.7 代码风格

- 提交前 `mvn -q -DskipTests compile» + `pwsh scripts/check.ps1» 全绿。⚙
- 改接口行为时再跑 `pwsh scripts/e2e.ps1`（22 个真 HTTP 用例，H2 内存库）。
- 禁止 `System.out.println»，用 `slf4j»。⚙
- 禁止通配 import（`import x.*»）。⚙
- 注释写「为什么」，不写「是什么」。
- 不留 `TODO»、调试输出、注释掉的死代码。

## 2.8 新增模块先用脚手架

```bash
pwsh scripts/new-module.ps1 <id> <Name>   # 例: pwsh scripts/new-module.ps1 expense Expense
```

一次生成 entity / mapper / dto / service / controller + H2 建表 + 台账行，**不要手抄**。
生成后按业务补字段、补 e2e、跑 `pwsh scripts/check.ps1`，再把台账状态改成 `have it`。

## 3. 变更流程

非平凡改动先写变更说明（`docs/changes/<kebab-name>.md»）：为什么改、动哪些文件、怎么验证。
一次改动只做一件事，PR 不超过 ~400 行。

## 4. 提交信息

`type(scope): 用户可感知的变化»，类型只有 `feat fix docs chore refactor test»。

- 写**为什么**，不写**做了什么**。
- 禁止「优化代码」「修复问题」这类空话。
- 例：`feat(attendance): 考勤历史支持按姓名查询，工号优先»。

## 4.5 前端

页面在 `frontend/`（Vue 3 + Vite），后端只出 JSON，不再做服务端渲染。
前端规则见 `../frontend/AGENTS.md`。

## 5. 与 go-hrms 的对齐

- 功能进度记在 `docs/port-ledger.json`，状态只有 `have it` / `missing` / `differs on purpose`。
- 有意与 go 版不同的地方，必须同时写进 `docs/port-differences.md`，否则算 bug。
- 行为不一致时：**先看 go 版怎么做的**；确认 go 版是 bug 才允许保留差异，并在代码注释里写明理由。

## 鉴权

- 接口级：`auth/AuthorizationInterceptor` 按 `RouteRules` → `PermissionMatrix` 拦，没登记的接口默认 403
- 行级：`auth/AccessGuard`——normal 只能动自己的（`requireSelfIfNormal`），站内消息任何角色只能动自己的（`requireSelf`），列表接口用 `restrictToList` 把 all 收窄成自己
- 角色：`config/IdentityResolver` 查当前分公司库的 authority 表，不信任 cookie
- 403 走 HTTP 状态码 + `{status:403,message}`，不新增业务码；e2e 里 supersys 的操作用 `rootCookie()`
- 新增接口的三件事：Controller → `RouteRules` 登记 → 前端 `usePermission` 同步
