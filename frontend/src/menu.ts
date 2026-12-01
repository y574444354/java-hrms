/**
 * 侧边栏菜单，按角色分组，结构与 go 版 static/api/init_{role}.json 一一对应。
 *
 * go 的三套菜单：
 *   supersys：部门 / 职级 / 员工信息 / 登陆密码 / 角色权限 / 管理员管理
 *   sys      ：员工 / 通知 / 考勤(上报/历史/审批) / 薪酬(发放/套账/历史) / 招聘(信息/候选人) / 考试(信息/历史)
 *   normal   ：同 sys，但没有「工资发放」
 *
 * 本版多一个「消息中心」（替代短信）。「管理员管理」已并入员工管理行操作，不再单列。
 */
export interface MenuNode {
  title: string
  path?: string
  children?: MenuNode[]
}

const attendance = (): MenuNode[] => [
  { title: '考勤上报', path: '/attendance-records?create=1' },
  { title: '考勤历史', path: '/attendance-records' },
  { title: '考勤审批', path: '/attendance' },
]

const salary = (withPay: boolean): MenuNode[] => [
  ...(withPay ? [{ title: '工资发放', path: '/salary-records' }] : []),
  { title: '工资套账', path: '/salaries' },
  { title: '工资历史', path: '/salary-records?scope=paid' },
]

const recruit = (): MenuNode[] => [
  { title: '信息管理', path: '/recruitments' },
  { title: '候选人管理', path: '/candidates' },
]

const exam = (): MenuNode[] => [
  { title: '考试信息', path: '/examples' },
  { title: '考试历史', path: '/exam-history' },
]

const common = (children: MenuNode[]): MenuNode[] => [{ title: '常用功能', children }]

export const MENUS: Record<string, MenuNode[]> = {
  supersys: common([
    { title: '部门管理', path: '/departments' },
    { title: '职级管理', path: '/ranks' },
    { title: '员工信息管理', path: '/staff' },
    { title: '登陆密码管理', path: '/passwords' },
    { title: '角色权限管理', path: '/authorities' },
    { title: '消息中心', path: '/messages' },
  ]),
  sys: common([
    { title: '员工管理', path: '/staff' },
    { title: '通知管理', path: '/notifications' },
    { title: '消息中心', path: '/messages' },
    { title: '考勤管理', children: attendance() },
    { title: '薪酬管理', children: salary(true) },
    { title: '招聘管理', children: recruit() },
    { title: '考试管理', children: exam() },
  ]),
  normal: common([
    { title: '员工管理', path: '/staff' },
    { title: '通知管理', path: '/notifications' },
    { title: '消息中心', path: '/messages' },
    { title: '考勤管理', children: attendance() },
    { title: '薪酬管理', children: salary(false) },
    { title: '招聘管理', children: recruit() },
    { title: '考试管理', children: exam() },
  ]),
}

/** 按角色取菜单；认不出的角色按 normal 处理，避免空菜单。 */
export function menuFor(role: string | undefined): MenuNode[] {
  return MENUS[role ?? ''] ?? MENUS.normal
}
