# HRMS

人力资源管理系统，前后端分离。

| 目录 | 说明 | 技术栈 |
| --- | --- | --- |
| `backend/` | HTTP API，只出 JSON | Java 17 · Spring Boot 3 · MyBatis-Plus · MySQL |
| `frontend/` | 管理界面 | Vue 3 · Vite · TypeScript · Element Plus |

## 跑起来

```bash
# 后端（终端 1）
cd backend
mvn -q -DskipTests package
java -jar target/java-hrms-0.1.0.jar --spring.profiles.active=local

# 前端（终端 2）
cd frontend
npm install
npm run dev          # http://localhost:5173，/api 代理到 8081
```

登录：`admin / admin1 / C001`。

## 数据迁移（从 go 版搬数据）

go 版的数据在 sqlite 里（`go-hrms/data/hrms_C001.db`），本版用 MySQL。搬数据：

```bash
node scripts/migrate-from-go.mjs                 # sqlite → sql/mysql/data_C001.sql
node scripts/verify-migration.mjs                # 灌进 H2 逐表比行数（不需要 MySQL）
# 再用 mysql 客户端导入 sql/mysql/schema.sql + data_C001.sql + indexes.sql
```

细节、行数对照、源库的脏数据问题见 [docs/data-migration.md](docs/data-migration.md)。

## 验证

```bash
pwsh scripts/verify.ps1          # 后端 7 项 + 前端 4 项，秒级
pwsh scripts/verify.ps1 -E2E     # 再加 22 个后端 HTTP 用例
pwsh scripts/e2e-web.ps1         # 前端 e2e（Playwright，真浏览器）
pwsh parity/run.ps1              # 与 go 版的差分对照 + 不变量（25 个用例）
pwsh scripts/verify.ps1 -Parity  # 把差分并进总验证
cd backend && pwsh scripts/mutation.ps1   # 变异测试：确认测试真的会红
```

## 新增模块

```bash
cd backend  && pwsh scripts/new-module.ps1 <id> <Name>
cd frontend && npm run new:page -- <Name> <id> <菜单名>
```

两条命令生成可编译的前后端竖切片，不手抄。

## 验证体系

完整的验证方法与现状见 [docs/verification.md](docs/verification.md)。

## 规则

- 全局约定：`AGENTS.md`
- 后端红线：`backend/AGENTS.md`
- 前端红线：`frontend/AGENTS.md`
