---
name: hrms-module
description: 在 Java HRMS 里新增或修改一个业务模块（表、接口、页面、权限），与 go 版对齐。当用户要求「把 XX 模块移植过来」「加一个 XX 管理」「给 XX 加查询」时使用。不要在只改样式或只改文案时使用。
---

# 移植 / 新增一个业务模块

每一步都有验收点。全部通过再提交。

## 0. 先用脚手架

```bash
# 后端（在 backend/）
pwsh scripts/new-module.ps1 <id> <Name>
# 前端（在 frontend/）
npm run new:page -- <Name> <id> <菜单名>
```

生成的是**可编译的完整竖切片**（entity/mapper/dto/service/controller + 建表 + 台账 + 前端 api/页面/路由/菜单），先让它跑通再加业务字段。

## 0.1 先读参照实现

- `../go-hrms/handler/<domain>.go» 看路由与应答码
- `../go-hrms/service/<domain>.go» 看业务与事务
- `../go-hrms/model/<domain>.go» 看字段与 DTO
- `../go-hrms/views/<domain>_*.html» 看前端怎么调

## 1. 实体

- `entity/<Domain>.java»，字段与 go 版 struct 一一对应
- 验收：`mvn -q -DskipTests compile»

## 2. Mapper

- `mapper/<Domain>Mapper.java» 继承 `BaseMapper<Domain>»
- 复杂查询写 `resources/mapper/<Domain>Mapper.xml»

## 3. DTO

- `dto/<Domain>CreateDTO.java» / `<Domain>EditDTO.java»
- 字段名、JSON 名与 go 版保持一致

## 4. Service

- `service/<Domain>Service.java»
- 方法名与 go 版 service 函数同名
- 跨表写操作加 `@Transactional»
- 分页：不传 `page» = 查全量
- 验收：无 `HttpServletRequest» 依赖

## 5. Controller

- `controller/<Domain>Controller.java»
- 路由逐字对齐 go 版 `main.go»（含 HTTP 方法）
- 返回 `ApiResult.ok()» / `ApiResult.page()»；异常交给全局处理器
- 验收：`pwsh scripts/check.ps1»

## 6. 页面

- 复用 go 版 `views/» 模板，不改前端判定逻辑（`status == 2000»）
- 若必须改，先确认 go 版同样需要改

## 7. 台账

- 把 `docs/port-ledger.json» 里对应行的 `status» 改成 `have it»

## 8. 收尾

- `pwsh scripts/check.ps1» 全绿
- `/rmslop» 清一次
- 提交：`feat(<domain>): 用户能做什么»
