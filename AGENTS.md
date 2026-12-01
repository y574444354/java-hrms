# AGENTS.md — HRMS 仓库

前后端分离：`backend/` 只出 JSON，`frontend/` 是独立的 Vue 3 应用。

## 结构

| 路径 | 作用 | 规则 |
| --- | --- | --- |
| `backend/` | Spring Boot API + 13 个业务模块 | `backend/AGENTS.md` |
| `frontend/` | Vue 3 + Vite 界面 | `frontend/AGENTS.md` |
| `.opencode/` | 提交/学习/去 AI 味命令，加模块技能 | 本文件 |

## 红线（两端都适用）

1. **业务码是契约**：`2000` 成功 / `2001` 校验失败 / `5000` 查询失败 / `5001` 绑定失败 / `5002` 业务失败。前端按 `status === 2000` 判定，后端不许自创。
2. **鉴权是 cookie** `user_cookie = 角色_工号_分公司ID_姓名(base64)`，前端 `withCredentials`，后端按它选分公司库。
3. **改接口必须同步三处**：后端 Controller、`frontend/src/api/*`、`backend/docs/port-ledger.json`（如涉及）。
4. **差异要留痕**：与 go 版不同的行为写进 `backend/docs/port-differences.md`，否则算 bug。

## 验证

```bash
cd backend  && pwsh scripts/check.ps1     # 每次提交前，秒级
cd backend  && pwsh scripts/e2e.ps1       # 改接口行为时
cd frontend && npm run build              # 改前端时
```

## 文档地图

- `backend/docs/port-ledger.json` —— 后端 13 个模块的对齐台账
- `backend/docs/views-audit.md` —— go 版 64 个页面的接口/权限审计
- `frontend/docs/page-ledger.json` —— 64 个页面的移植进度（当前 3 个）
