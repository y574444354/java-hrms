# 需求与数据结构

对齐 `go-hrms»。实现进度见 `port-ledger.json»。

## 角色

| 角色 | 代码 | 说明 |
| --- | --- | --- |
| 超级管理员 | `supersys» | 系统最高权限 |
| 系统管理员 | `sys» | 各部门 HR 专员 |
| 普通员工 | `normal» | 只能看自己的数据 |

## 模块

| 模块 | go 版入口 | 主要表 |
| --- | --- | --- |
| 账号与登录 | `handler/account.go» | `account» |
| 员工 | `handler/staff.go» | `staff» |
| 部门 | `handler/department.go» | `department» |
| 职级 | `handler/rank.go» | `rank» |
| 考勤 | `handler/attend.go» | `attendance_record» |
| 薪资 | `handler/salary.go» | `salary» `salary_record» |
| 招聘 | `handler/recruitment.go» | `recruitment» |
| 候选人 | `handler/candidate.go» | `candidate» |
| 考试 | `handler/example.go» | `example» `example_item» `example_score» |
| 通知 | `handler/notification.go» | `notification» |
| 权限 | `handler/authority.go» | `authority» `authority_detail» |
| 分公司 | `handler/company.go» | `branch_company» |

## 必须与 go 版一致的约定

1. 应答码 `2000/2001/5000/5001/5002»
2. cookie `user_cookie = 角色_工号_分公司ID_姓名(base64)»
3. 库名 `hrms_<分公司ID>»
4. 分页参数 `page» / `limit»；不传 `page» = 查全量
5. 路由路径与 http 方法（前端页面直接复用，改了就 404）
