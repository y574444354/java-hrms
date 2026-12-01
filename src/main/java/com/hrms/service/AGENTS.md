# service/ — 业务与事务

- 类名 `XxxService»，对外方法名与 go 版 service 函数同名，便于对照。
- 业务失败抛 `BizException»，不要返回 null 表示失败，也不要自己造响应码。
- 跨表写操作加 `@Transactional»。
- 分页：`page» 为空表示查全量（与 go 版 `AcceptPage» 的 `-1,-1» 等价）。
- **禁止**碰 `HttpServletRequest» / `HttpServletResponse»；需要租户用 `TenantContext»。
- 不要吞异常：要么抛 `BizException»，要么让它冒泡到全局处理器。
