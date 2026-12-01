// M5 不变量：不比对两端输出，而是验证每条记录都满足业务恒等式
// 用法: node parity/invariants.mjs（需要 go:8888 与 java:8890 已启动）

// go 的 RandomID 用秒级种子：与上一阶段（差分用例）落在同一秒时，业务 ID 会重复，
// 审批按 id 取到的可能是别人的考勤。这里等过一秒，避开这个已知缺陷。
await new Promise((resolve) => setTimeout(resolve, 1500))

const sides = { go: 'http://localhost:8888', java: 'http://localhost:8890' }
const run = String(Date.now()).slice(-6)
const results = []

function check(side, name, ok, detail) {
  results.push({ side, name, ok, detail: detail || '' })
}

function pick(obj, key) {
  if (obj == null) return undefined
  if (key in obj) return obj[key]
  const lower = key.toLowerCase()
  for (const k of Object.keys(obj)) if (k.toLowerCase() === lower) return obj[k]
  return undefined
}

async function call(base, method, path, body, cookie) {
  const headers = { 'Content-Type': 'application/json' }
  if (cookie) headers.Cookie = 'user_cookie=' + cookie
  const response = await fetch(base + path, { method, headers, body: body ? JSON.stringify(body) : undefined })
  const text = await response.text()
  let json
  try {
    json = JSON.parse(text)
  } catch {
    json = text
  }
  const setCookie = response.headers.get('set-cookie') || ''
  const match = setCookie.match(/user_cookie=([^;]+)/)
  return { status: response.status, json, cookie: match ? match[1] : null }
}

async function login(base) {
  const r = await call(base, 'POST', '/account/login', { staff_id: 'admin', user_password: 'admin1', branch_id: 'C001' })
  return r.cookie
}

async function runSide(side, base) {
  const cookie = await login(base)
  if (!cookie) {
    check(side, '登录', false, '拿不到 cookie')
    return
  }

  const staff = await call(base, 'POST', '/staff/create', {
    staff_name: '不变量' + run, leader_staff_id: '', birthday_str: '1995-05-20',
    identity_num: '110101199' + run, sex_str: '男', nation: '汉', school: '示例大学',
    major: '软件工程', edu_level: '本科', base_salary: 12000, card_num: '622200' + run,
    rank_id: 'R001', dep_id: 'D001', email: 'inv' + run + '@example.com', phone: 13900000000,
    entry_date_str: '2024-07-01',
  }, cookie)
  if (staff.json.status !== 2000 || !pick(staff.json.msg, 'staff_id')) {
    check(side, '前置：创建员工', false, 'HTTP ' + staff.status + ' ' + JSON.stringify(staff.json).slice(0, 160))
    return
  }
  const staffId = pick(staff.json.msg, 'staff_id')

  const salary = await call(base, 'POST', '/salary/create', { staff_id: staffId, staff_name: '不变量' + run, base: 10000, subsidy: 1000, bonus: 2000, commission: 500, other: 0, fund: 1 }, cookie)
  if (salary.json.status !== 2000) check(side, '前置：创建套账', false, JSON.stringify(salary.json).slice(0, 160))

  const att = await call(base, 'POST', '/attendance_record/create', { staff_id: staffId, staff_name: '不变量' + run, date: '2026-05', work_days: 22, leave_days: 0, overtime_days: 2 }, cookie)
  if (att.json.status !== 2000) check(side, '前置：上报考勤', false, JSON.stringify(att.json).slice(0, 160))

  const list = await call(base, 'GET', '/attendance_record/query/' + staffId, null, cookie)
  const attendanceId = pick(pick(list.json.msg, '0') || (list.json.msg && list.json.msg[0]), 'attendance_id')
  if (!attendanceId) check(side, '前置：拿到考勤 ID', false, JSON.stringify(list.json).slice(0, 160))
  const approved = await call(base, 'GET', '/attendance_record/approve_accept/' + attendanceId, null, cookie)
  if (approved.json.status !== 2000) check(side, '前置：审批通过', false, JSON.stringify(approved.json).slice(0, 160))

  const records = await call(base, 'GET', '/salary_record/query/' + staffId, null, cookie)
  if (process.env.INV_DEBUG) {
    console.log('DEBUG ' + side + ' staffId=' + staffId + ' attendanceId=' + attendanceId)
    console.log('  staff=' + JSON.stringify(staff.json).slice(0, 200))
    console.log('  salary=' + JSON.stringify(salary.json).slice(0, 200))
    console.log('  att=' + JSON.stringify(att.json).slice(0, 200))
    console.log('  list=' + JSON.stringify(list.json).slice(0, 300))
    console.log('  approve=' + JSON.stringify(approved.json).slice(0, 200))
    console.log('  records=' + JSON.stringify(records.json).slice(0, 300))
  }
  const rows = records.json.msg || []
  check(side, '算薪记录恰好 1 条', rows.length === 1,
    '实际 ' + rows.length + ' · approve=' + JSON.stringify(approved.json).slice(0, 120) + ' · records=' + JSON.stringify(records.json).slice(0, 160))

  const record = rows[0] || {}
  const income = ['base', 'subsidy', 'bonus', 'commission', 'other', 'overtime'].reduce((sum, k) => sum + Number(record[k] || 0), 0)
  const deduction = ['pension_insurance', 'unemployment_insurance', 'medical_insurance', 'housing_fund'].reduce((sum, k) => sum + Number(record[k] || 0), 0)
  const diff = Math.abs(income - deduction - Number(record.tax || 0) - Number(record.total || 0))
  check(side, '薪资恒等式：收入-五险-税=实发', diff <= 0.01, '差额 ' + diff.toFixed(6))
  check(side, '实发与税额非负', Number(record.total) >= 0 && Number(record.tax) >= 0, 'total=' + record.total + ' tax=' + record.tax)
  check(side, '生成时未发放', Number(record.is_pay) === 1, 'is_pay=' + record.is_pay)

  const page = await call(base, 'GET', '/staff/query/all?page=1&limit=1', null, cookie)
  const pageRows = page.json.msg || []
  check(side, '分页：rows ≤ limit 且 total ≥ rows', pageRows.length <= 1 && Number(page.json.total || 0) >= pageRows.length,
    'rows=' + pageRows.length + ' total=' + page.json.total)
}

async function runMessages() {
  const base = sides.java
  const cookie = await login(base)
  const title = '不变量通知' + run
  await call(base, 'POST', '/notification/create', { notice_title: title, notice_content: 'x', type: '紧急通知', date: '2026-12-01' }, cookie)
  const before = Number((await call(base, 'GET', '/message/unread_count/admin', null, cookie)).json.msg || 0)
  check('java', '紧急通知写入未读消息', before >= 1, '未读 ' + before)
  await call(base, 'POST', '/message/read_all/admin', null, cookie)
  const after = Number((await call(base, 'GET', '/message/unread_count/admin', null, cookie)).json.msg || 0)
  check('java', '全部已读后未读归零', after === 0, '未读 ' + after)
}

for (const [side, base] of Object.entries(sides)) {
  try {
    await runSide(side, base)
  } catch (e) {
    check(side, '执行异常', false, e.message)
  }
}
try {
  await runMessages()
} catch (e) {
  check('java', '消息不变量异常', false, e.message)
}

const failed = results.filter((r) => !r.ok)
for (const r of results) {
  console.log((r.ok ? '  [OK]   ' : '  [FAIL] ') + r.side + ' · ' + r.name + (r.detail ? ' — ' + r.detail : ''))
}
console.log('')
console.log('通过 ' + (results.length - failed.length) + ' / ' + results.length)
process.exit(failed.length === 0 ? 0 : 1)
