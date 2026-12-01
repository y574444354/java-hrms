# config/ — 配置与租户

- `TenantContext` 是**唯一**的分公司上下文入口；业务代码只读 `current()`。
- 只有两处可以 `set()`：`TenantFilter`（cookie）和 `AccountService.login`（登录时还没有 cookie）。别处禁止。
- `TenantFilter» 负责解析 cookie 与清理，不要在别处 `set»。
- `DynamicDataSource» 的路由键必须是 `hrms_<分公司ID>»，与 `application.yml» 的 tenant id 对齐。
- **禁止**在业务代码里 `new» 数据源、拼库名、读 cookie。
- 新增租户只改 `application.yml»，不改代码。
