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
npx playwright test smoke       # 冒烟：菜单 / 弹窗 / 员工全链路 / 17 列 / 登出 / normal 菜单 / 无 JS 报错
npx playwright test flows       # 写流程：导入 / 通知 / 薪酬链 / 招聘 / 候选人 / 真改密 / supersys / 响应式
npx playwright test e2e/staff.spec.ts   # 单个文件
```

登录态由 `e2e/auth.setup.ts` 生成一次（`e2e/.auth/user.json`），其它用例复用，不重复登录。

浏览器来源（默认用本机 Chrome，省 150MB 下载）：

| 环境变量 | 作用 |
| --- | --- |
| `PW_CHANNEL=bundled` | 用 Playwright 自带 chromium（先 `npx playwright install chromium`） |
| `PW_EXECUTABLE=<chrome.exe 路径>` | 直接指定可执行文件；内网下不动自带 chromium 时，可指向 `%LOCALAPPDATA%\ms-playwright\chromium-*\chrome-win64\chrome.exe` |

写用例时三个常踩的坑（`smoke.spec.ts` 里都有现成写法）：

- **Element Plus 下拉**：关掉的上拉会淡出 ~200ms，期间 `getByRole('option').first()` 命中的是旧浮层，点击一直等。要用输入框的 `aria-controls` 找到本次打开的 listbox
- **`.el-dialog`**：详情弹窗和表单弹窗会同时在 DOM 里，一律取 `.el-dialog:visible` 的最后一个
- **`el-upload`**：外层容器也带 `role=button`，`getByRole('button')` 会命中两个，直接找内层 `button`
- **已登录时去 `/login`** 会被守卫弹回 `/staff`，换账号前先 `logout()`（`helpers.ts` 的 `login` 已经处理）
- **写流程的数据**：审批页只显示「我是他上级」的考勤、套账一人一份——用 `createStaffViaApi` 造一个上级为 admin 的临时员工，跑完删掉
- 公共定位器 / 登录登出 / 建员工都在 `e2e/helpers.ts`，别在用例里再写一套

## 权限按钮

页面不判断角色字符串，统一用 `usePermission()`：

```ts
const { can, canOnRow } = usePermission()
can('staff', 'create')                     // 这个角色能不能新增员工
canOnRow('staff', 'update', row.staff_id)  // 行内操作：有权限，且 normal 只能操作自己那行
```

- 矩阵在 `src/composables/usePermission.ts`，是后端 `PermissionMatrix.java` 的副本，**两边必须一致**；它只负责藏按钮，真正的拦截在后端（接口 403）
- supersys 专页（部门 / 职级 / 角色权限 / 密码）被 sys 打开时显示「没有权限」空态（`forbidden`），不是空表格加红色报错
- 后端 403 会被 `http.ts` 转成 `ApiError(403, message)`，页面照常 `ElMessage.error(e.message)`

## 响应式

断点 **992px**，三处必须一起改，不然窄屏会挤成一团：

| 位置 | 规则 |
| --- | --- |
| `DefaultLayout.vue` | `< 992px` 侧栏收进 `el-drawer`，顶栏出 ☰；侧栏内容在 `SideMenu.vue`，固定侧栏和抽屉共用 |
| `DefaultLayout.vue` | `< 600px` 顶栏只留姓名，分公司和角色标签隐藏 |
| `styles.css` | `< 992px`：`.toolbar` 折行、搜索框满宽、分页居中折行、弹窗宽度 `auto`；表格的固定操作列取消固定（Element 的 `position: sticky` 带 `!important`，选择器要比它长才盖得住） |

## 菜单

侧边栏按角色取 `src/menu.ts` 的配置，结构与 go 版 `static/api/init_{supersys,sys,normal}.json` 一一对应：

- 一级 `常用功能`，其余按「模块 → 子页面」两级
- supersys：部门 / 职级 / 员工信息 / 登陆密码 / 角色权限
- sys：员工 / 通知 / 考勤(上报·历史·审批) / 薪酬(发放·套账·历史) / 招聘 / 考试
- normal：同 sys，但没有「工资发放」
- 「消息中心」是本版新增（替代短信）；「管理员管理」并入员工管理的行操作，不单列

**新增页面必须同时改 `src/menu.ts`**，否则菜单里进不去。

## 配色

白色顶栏 + **中灰蓝**侧栏，三级用三档底色拉开层次（不要压成一坨）：

| 层级 | 元素 | 底色 | 文字 |
| --- | --- | --- | --- |
| 品牌 | `.brand` | `#2c3e50` | `#fff` 700 |
| 一级（分组标题「常用功能」） | `.group-title > .el-sub-menu__title` | `#2c3e50` | `#fff` 600 |
| 二级（模块行） | `.module-item` / `.module-title > .el-sub-menu__title` | 侧栏底 `#34495e`，行间 1px `rgba(255,255,255,.05)` 分隔 | `#d6e0ea` |
| 二级展开中 | `.module-title.is-opened > .el-sub-menu__title` | `#2b3a48` | `#fff` |
| 三级（子页面） | `.module-title .el-menu` / `.el-menu-item` | `#263544`，缩进 60px，13px | `#a9bacd` |
| 选中 | `.el-menu-item.is-active` | `#409eff` | `#fff` 600，左侧 3px `#a9d3ff` |

要点：

- 一级、二级、三级必须是三档不同底色，只改文字色仍会「一大坨」
- `.el-menu-item` / `.el-sub-menu__title` 要显式 `background-color: transparent`，否则 Element 默认白底块会压在深底上
- 漏掉 `.el-sub-menu__title` 的上色会出现深底深字（这就是最初「太黑」的根因）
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
