# java-hrms

HRMS 的 Java 实现，与 `go-hrms» 功能对齐。Spring Boot 3 + MyBatis-Plus + MySQL，Java 17。

## 跑起来

```bash
mvn -q -DskipTests compile
mvn spring-boot:run
curl http://localhost:8888/ping
```

## 规则

- 红线：`AGENTS.md»
- 地图：`ARCHITECTURE.md»
- 需求与表结构：`docs/REQUIREMENTS.md»
- 与 go 版的对齐进度：`docs/port-ledger.json»
- 护栏：`pwsh scripts/check.ps1»
- 端到端：`pwsh scripts/e2e.ps1`（真 HTTP + 内存库，16 个用例）

## 前端

```bash
cd ../frontend
npm install
npm run dev     # http://localhost:5173，/api 代理到后端 8888
```

前端在仓库的 `../frontend/`，是 Vue 3 + Vite 的独立应用；本目录只提供 JSON 接口。
