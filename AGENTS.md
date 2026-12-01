# AGENTS.md — HRMS 仓库

前后端分离：`backend/` 只出 JSON，`frontend/` 是独立的 Vue 3 应用。

## 结构

| 路径 | 作用 | 规则 |
| --- | --- | --- |
| `backend/` | Spring Boot API + 13 个业务模块 | `backend/AGENTS.md` |
| `frontend/` | Vue 3 + Vite 界面 | `frontend/AGENTS.md` |
| `sql/mysql/` | MySQL 建表 DDL + 从 go 迁来的数据（脚本生成） | `docs/data-migration.md` |
| `scripts/migrate-from-go.mjs` / `verify-migration.mjs` | sqlite → SQL / 迁移校验 | 同上 |
| `.opencode/` | 提交/学习/去 AI 味命令，加模块技能 | 本文件 |

## 红线（两端都适用）

1. **业务码是契约**：`2000` 成功 / `2001` 校验失败 / `5000` 查询失败 / `5001` 绑定失败 / `5002` 业务失败。前端按 `status === 2000` 判定，后端不许自创。
2. **鉴权是 cookie + 角色矩阵** `user_cookie = 角色_工号_分公司ID_姓名(base64)`，前端 `withCredentials`，后端按它选分公司库；**角色以账号表为准，cookie 里的角色段不可信**。接口按 `backend/.../auth/PermissionMatrix.java` 校验，**新增接口必须在 `auth/RouteRules.java` 登记，否则默认 403**；前端用 `usePermission().can()` 藏按钮，矩阵改了两边一起改。
3. **改接口必须同步三处**：后端 Controller、`frontend/src/api/*`、`backend/docs/port-ledger.json`（如涉及）。
4. **差异要留痕**：与 go 版不同的行为写进 `backend/docs/port-differences.md`，否则算 bug。

## 验证

```bash
cd backend  && pwsh scripts/check.ps1     # 每次提交前，秒级
cd backend  && pwsh scripts/e2e.ps1       # 改接口行为时
cd frontend && npm run build              # 改前端时
pwsh scripts/e2e-web.ps1                  # 前端 e2e（真浏览器 + 真后端）
pwsh parity/run.ps1                       # 与 go 版的差分对照 + 不变量（M4/M5）
cd backend && pwsh scripts/mutation.ps1   # 变异测试（M6）
```

## 文档地图

- `docs/ui-comparison.md` —— 与 go 版的界面差异（列/按钮/弹窗字段，脚本生成）
- `docs/verification.md` —— 迁移验证体系（观察面、M1–M6、已知差异）
- `docs/data-migration.md` —— go 的 sqlite 数据怎么搬进 MySQL（行数对照、源库脏数据）
- `docs/refactor-playbook.md` —— 这次重构沉淀的最佳实践（开工前 / 验证分层 / 迁移 / e2e / 权限 / 环境，最后一节是可抄的 checklist）

- `backend/docs/port-ledger.json` —— 后端 13 个模块的对齐台账
- `backend/docs/views-audit.md` —— go 版 64 个页面的接口/权限审计
- `frontend/docs/page-ledger.json` —— 64 个页面的移植进度（当前 3 个）

## 踩坑记录（/learn 沉淀）

- PowerShell 5.1 读**无 BOM** 的 UTF-8 脚本会按 GBK 解码，中文能把换行吞掉导致解析失败；本仓库所有 `.ps1` 一律带 BOM 写入。
- 起服务验证前先杀端口占用，否则请求打到上一个进程，表现为「改了没生效」。
- go 版把**空列表**返回成 2001；前端在 `src/api` 层统一归一成空数组，页面不判断 2001。
- 招聘等后端 DTO 是全字段必填；表单必须给可用默认值（面议 / 不限 / 暂无描述），否则只填名称就 5001。
- `mvn` 输出走管道时 `$LASTEXITCODE` 不可靠；先重定向到文件再判断。
- Vite 开发服务器默认只监听 `localhost`；curl 用 `localhost`，不要用 `127.0.0.1`。
- go 的随机 ID 是秒级种子，**历史数据里有重复的 dep_id / rank_id**；员工列表 join 前必须先按 id 聚合，否则行数会被乘开（195 → 214）。迁移数据在 `sql/mysql/`，校验脚本会逐表比行数。
- 前端类型必须诚实：`http` 返回 `ApiResult<T>`，不要用 `http.get<unknown, ApiResult<T>>` 糊过去（vue-tsc 会拦）。
