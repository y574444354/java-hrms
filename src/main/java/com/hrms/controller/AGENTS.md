# controller/ — 接参与转发

- 类名 `XxxController»，路由 `/xxx»，与 go 版路径逐字对齐（前端页面直接复用）。
- 参数用 `@Valid @RequestBody XxxCreateDTO» / `@RequestParam»；校验失败交给全局处理器 → 5001。
- 成功返回 `ApiResult.ok()» / `ApiResult.page()»；**不要自己拼 status 数字**。
- **禁止** import `com.hrms.mapper»、禁止写业务判断、禁止 try/catch 包住 service 调用。
- 需要当前分公司就 `TenantContext.current()»，不要自己读 cookie。
- 依赖一律构造器注入。
