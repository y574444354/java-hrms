# frontend/ — Vue 3 前端

后端只出 JSON，页面全部在这里。红线与后端共用根目录的 `AGENTS.md`，本文件只补前端特有的。

## 技术栈

Vue 3 + Vite + TypeScript + Element Plus + Pinia + Vue Router。

## 跑起来

```bash
npm install
npm run dev        # http://localhost:5173，/api 由 Vite 代理到后端 8081
npm run build      # 产物在 dist/
npm run typecheck  # vue-tsc
```

## 前端 e2e

```bash
pwsh scripts/e2e-web.ps1        # 清端口 → 打包后端 → 起 Vite → 跑 Playwright
npx playwright test e2e/staff.spec.ts   # 单个用例
```

登录态由 `e2e/auth.setup.ts` 生成一次（`e2e/.auth/user.json`），其它用例复用，不重复登录。

## 菜单

侧边栏按角色取 `src/menu.ts` 的配置，结构与 go 版 `static/api/init_{supersys,sys,normal}.json` 一一对应：

- 一级 `常用功能`，其余按「模块 → 子页面」两级
- supersys：部门 / 职级 / 员工信息 / 登陆密码 / 角色权限
- sys：员工 / 通知 / 考勤(上报·历史·审批) / 薪酬(发放·套账·历史) / 招聘 / 考试
- normal：同 sys，但没有「工资发放」
- 「消息中心」是本版新增（替代短信）；「管理员管理」并入员工管理的行操作，不单列

**新增页面必须同时改 `src/menu.ts`**，否则菜单里进不去。

## 配色

侧边栏是**浅色**（`#f7f8fa` 底 + `#4a5568` 字 + `#2563eb` 选中，选中项左侧 3px 蓝条），与白色顶栏同一套浅色系。
不要在 `DefaultLayout.vue` 里改回深色（历史上用的 `#1f2d3d` 会被判定为「发黑」）。

- 一级、二级标题要一起上色：漏掉 `.el-sub-menu__title` 会出现深色字压在深色底上
- 选中态用浅蓝底 + 蓝字 + 左侧色条，不要用反色块
- 顶栏姓名和角色标签相同时（admin 的名字是「系统管理员」）只显示一次

## 规则

- **只用 `src/api/*` 里的封装**，不要在组件里直接写 axios 或拼 URL。
- 请求一律走 `/api` 前缀，由 Vite 代理转发；不要硬编码 `http://localhost:8081`。
- 后端成功码是 `status === 2000`，不是 HTTP 200；`http.ts` 已经把非 2000 转成 `ApiError`。
- 鉴权是 cookie（`user_cookie`），请求要带 `withCredentials`；登录态从 cookie 解析，不要另存 token。
- 未登录统一由路由守卫跳 `/login`，页面里不要各写一套跳转。
- 金额、日期一律用后端返回的字段名（snake_case），不要在 api 层改名。

## 加一个页面

先跑脚手架，它会生成 api + 列表页 + 路由 + 菜单：

```bash
npm run new:page -- <Name> [route] [菜单名]   # 例: npm run new:page -- Expense expense 费用报销
```

然后按业务改这四处：

1. `src/api/<module>.ts`：按后端路由封装函数与类型
2. `src/views/<Name>.vue`：页面
3. `src/router/index.ts`：加路由（放在 DefaultLayout 的 children 下）
4. `src/layouts/DefaultLayout.vue`：加菜单项
5. `npm run build` 通过
