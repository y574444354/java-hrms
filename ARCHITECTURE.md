# ARCHITECTURE.md — Java HRMS

> 只回答两个问题：**东西在哪**、**请求怎么走**。红线在 `AGENTS.md»。

## 1. 请求链路

```text
浏览器 / curl
   │  Cookie: user_cookie=角色_工号_分公司ID_姓名(base64)
   ▼
TenantFilter (config/)
   │  解析第 3 段 → TenantContext.set(branchId)
   ▼
Controller (controller/)
   │  接参 → 调 Service → 返回 ApiResult
   ▼
Service (service/)
   │  业务、事务、分页
   ▼
Mapper (mapper/)  ── MyBatis-Plus
   │
   ▼
DynamicDataSource (config/)  按 hrms_<branchId> 选库
```

## 2. 目录职责

| 路径 | 作用 |
| --- | --- |
| `src/main/java/com/hrms/HrmsApplication.java» | 入口，端口 8888，`@MapperScan» |
| `common/» | `ResultCode» `ApiResult» `BizException» `GlobalExceptionHandler» |
| `config/» | `TenantContext» `TenantFilter» `DynamicDataSource» `DataSourceConfig» `HrmsProperties» |
| `controller/» | 只做接参与转发 |
| `service/» | 业务实现 |
| `mapper/» | MyBatis-Plus Mapper 接口 |
| `entity/» | 表映射 |
| `dto/» | 入参 / 出参 |
| `src/main/resources/application.yml» | 端口、分公司库列表 |
| `docs/port-ledger.json» | 与 go 版的功能对齐台账 |
| `scripts/check.ps1» | 护栏 |

## 3. 多分公司分库

`application.yml» 里每个分公司一项：

```yaml
hrms:
  tenants:
    - id: C001
      url: jdbc:mysql://127.0.0.1:3306/hrms_C001...
```

`DataSourceConfig» 为每个填区建一个 Hikari 连接池，键是 `hrms_<id>»；
`DynamicDataSource.determineCurrentLookupKey()» 返回当前线程的 `hrms_<分公司ID>»。

启动时**不连数据库**（Hikari 懒初始化），所以没有 MySQL 也能起服务、跑 `/ping»。

## 4. 响应格式（与 go 版一致）

```json
{ "status": 2000, "msg": "pong" }
{ "status": 2000, "total": 42, "msg": [ ... ] }
{ "status": 5001, "result": "..." }
HTTP 401 { "status": 401, "result": "Unauthorized" }
```

## 5. 什么时候该动哪个文件

| 要做的事 | 动这些 |
| --- | --- |
| 加一个业务模块 | `entity» → `mapper» → `dto» → `service» → `controller» |
| 加一个查询接口 | `controller» + `service» + `mapper» |
| 改表结构 | `entity» + `docs/sql/» 迁移脚本 + `port-ledger.json» |
| 改响应格式 | **不要改**，契约在 `ResultCode» / `ApiResult» |
| 加一个租户 | `application.yml» 的 `hrms.tenants» |
| 记录对齐进度 | `docs/port-ledger.json» |
