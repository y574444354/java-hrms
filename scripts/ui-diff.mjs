import { readFileSync, writeFileSync } from 'node:fs'

const GO = 'D:/workspace/codespace/code-lean/go-hrms'
const VUE = 'D:/workspace/codespace/code-lean/java-hrms/frontend/src/views'

const read = (p) => { try { return readFileSync(p, 'utf8') } catch { return '' } }
const uniq = (a) => [...new Set(a)]

const NOISE_COL = ['ID', '序号', '操作', 'CreatedAt', 'UpdatedAt']
function goCols(file) {
  const t = read(GO + '/views/' + file)
  return uniq([...t.matchAll(/\{field: '([^']+)'[^}]*title: '([^']+)'/g)].map((m) => m[2]))
    .filter((c) => !NOISE_COL.includes(c) && !/ID$/.test(c))
}
function goButtons(files) {
  const out = []
  for (const f of files) {
    const t = read(GO + '/views/' + f)
    for (const m of t.matchAll(/<button[^>]*>\s*([^<>{}]{1,12}?)\s*<\/button>/g)) out.push(m[1].trim())
    for (const m of t.matchAll(/lay-event="([a-z_]+)"/g)) out.push(m[1])
  }
  return uniq(out.map((s) => s.replace(/\s+/g, ''))).filter((s) => s && /[\u4e00-\u9fa5]/.test(s))
}
function goFields(files) {
  const out = []
  for (const f of files) {
    const t = read(GO + '/views/' + f)
    for (const m of t.matchAll(/name="([a-zA-Z_]+)"/g)) out.push(m[1])
  }
  return uniq(out).filter((s) => !['_csrf', 'example_excel', 'renderer', 'viewport', 'sex'].includes(s))
}
function vueCols(file) {
  const t = read(VUE + '/' + file)
  return uniq([...t.matchAll(/<el-table-column[^>]*label="([^"]+)"/g)].map((m) => m[1]))
}
function vueButtons(file) {
  const t = read(VUE + '/' + file)
  const out = []
  for (const m of t.matchAll(/<el-button[^>]*>\s*([^<{]+?)\s*<\/el-button>/g)) out.push(m[1].trim())
  return uniq(out)
}
function vueFormLabels(file) {
  const t = read(VUE + '/' + file)
  return uniq([...t.matchAll(/<el-form-item label="([^"]+)"/g)].map((m) => m[1]))
}

const modules = [
  { name: '员工', goCols: 'admin_staff_manage.html', goFiles: ['admin_staff_manage.html', 'staff_add.html', 'staff_edit.html'], vue: 'StaffList.vue' },
  { name: '通知', goCols: 'admin_notification_manage.html', goFiles: ['admin_notification_manage.html', 'admin_notification_add.html'], vue: 'NotificationList.vue' },
  { name: '考勤记录', goCols: 'attendance_history_manage.html', goFiles: ['attendance_history_manage.html', 'attendance_record_add.html'], vue: 'AttendanceRecordList.vue' },
  { name: '考勤审批', goCols: 'attendance_approve_manage.html', goFiles: ['attendance_approve_manage.html'], vue: 'AttendanceApprove.vue' },
  { name: '工资套账', goCols: 'salary_detail_manage.html', goFiles: ['salary_detail_manage.html', 'salary_detail_add.html'], vue: 'SalaryList.vue' },
  { name: '工资发放', goCols: 'salary_giving_manage.html', goFiles: ['salary_giving_manage.html'], vue: 'SalaryRecordList.vue' },
  { name: '招聘', goCols: 'recruitment_manage.html', goFiles: ['recruitment_manage.html', 'recruitment_add.html'], vue: 'RecruitmentList.vue' },
  { name: '候选人', goCols: 'candidate_manage.html', goFiles: ['candidate_manage.html', 'candidate_add.html'], vue: 'CandidateList.vue' },
  { name: '考试', goCols: 'example_manage.html', goFiles: ['example_manage.html', 'example_add.html'], vue: 'ExampleList.vue' },
  { name: '权限', goCols: 'authority_detail_manage.html', goFiles: ['authority_detail_manage.html', 'authority_detail_edit.html'], vue: 'AuthorityList.vue' },
  { name: '密码', goCols: 'password_manage.html', goFiles: ['password_manage.html', 'password_edit.html'], vue: 'PasswordList.vue' },
]

const diff = (a, b) => ({ onlyGo: a.filter((x) => !b.includes(x)), onlyVue: b.filter((x) => !a.includes(x)) })
const rows = []
for (const m of modules) {
  const gc = goCols(m.goCols), vc = vueCols(m.vue)
  const gb = goButtons(m.goFiles), vb = vueButtons(m.vue)
  const gf = goFields(m.goFiles), vf = vueFormLabels(m.vue)
  rows.push({
    name: m.name,
    cols: { go: gc, vue: vc, ...diff(gc, vc) },
    buttons: { go: gb, vue: vb, ...diff(gb, vb) },
    fields: { go: gf, vue: vf, ...diff(gf, vf) },
  })
}

const md = []
md.push('# go-hrms 与 java-hrms 界面差异对照')
md.push('')
md.push('> 由 scripts/ui-diff.mjs 从两边模板/组件抽取，勿手改。')
md.push('> 列 = 表格列；按钮 = 工具栏与行内操作；字段 = 新增/编辑弹窗字段。')
md.push('')
md.push('作者：鄢桥志')
md.push('')
for (const r of rows) {
  md.push('## ' + r.name)
  md.push('')
  md.push('| 维度 | 只在 go | 只在本版 |')
  md.push('| --- | --- | --- |')
  const fmt = (a) => (a.length ? a.join('、') : '—')
  md.push('| 表格列 | ' + fmt(r.cols.onlyGo) + ' | ' + fmt(r.cols.onlyVue) + ' |')
  md.push('| 按钮 | ' + fmt(r.buttons.onlyGo) + ' | ' + fmt(r.buttons.onlyVue) + ' |')
  md.push('| 弹窗字段 | ' + fmt(r.fields.onlyGo) + ' | ' + fmt(r.fields.onlyVue) + ' |')
  md.push('')
}
writeFileSync('D:/workspace/codespace/code-lean/java-hrms/docs/ui-comparison.md', md.join('\n') + '\n')
console.log(md.join('\n'))
