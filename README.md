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
npm run dev          # http://localhost:5173，/api 代理到 8888
```

登录：`admin / admin1 / C001`。

## 验证

```bash
cd backend  && pwsh scripts/check.ps1   # 编译 + 7 项护栏
cd backend  && pwsh scripts/e2e.ps1     # 16 个真 HTTP 用例
cd frontend && npm run build            # 前端构建
```

## 规则

- 全局约定：`AGENTS.md`
- 后端红线：`backend/AGENTS.md`
- 前端红线：`frontend/AGENTS.md`
