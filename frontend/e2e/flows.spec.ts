import { expect, test, type Page } from '@playwright/test'

/**
 * 写流程：增删改 + 跨模块链路 + 角色 + 响应式。全部用自己造的数据，跑完清理，不依赖库里已有多少行。
 * 真实浏览器 + 真实后端，登录态由 auth.setup.ts 生成。
 */

import {
  confirmBox,
  createStaffViaUi,
  deleteStaffViaApi,
  fill,
  fillDate,
  findRow,
  item,
  listboxOf,
  login,
  logout,
  pickFirst,
  save,
  search,
  toastHas,
  visibleDialog,
} from './helpers'

// ---------- 最小 xlsx（zip store），表头与 go 版 Excel 导入一致 ----------

function crc32(buf: Buffer): number {
  const table: number[] = []
  for (let i = 0; i < 256; i++) {
    let c = i
    for (let k = 0; k < 8; k++) c = c & 1 ? (0xedb88320 ^ (c >>> 1)) >>> 0 : c >>> 1
    table.push(c >>> 0)
  }
  let x = 0xffffffff
  for (const b of buf) x = table[(x ^ b) & 0xff] ^ (x >>> 8)
  return (x ^ 0xffffffff) >>> 0
}

function buildXlsx(rows: string[][]): Buffer {
  const cell = (v: string, i: number, r: number) =>
    '<c r="' + String.fromCharCode(65 + i) + (r + 1) + '" t="inlineStr"><is><t xml:space="preserve">' + v + '</t></is></c>'
  const sheet =
    '<?xml version="1.0" encoding="UTF-8" standalone="yes"?><worksheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main"><sheetData>' +
    rows.map((r, ri) => '<row r="' + (ri + 1) + '">' + r.map((v, i) => cell(v, i, ri)).join('') + '</row>').join('') +
    '</sheetData></worksheet>'
  const files: [string, string][] = [
    ['[Content_Types].xml', '<?xml version="1.0" encoding="UTF-8" standalone="yes"?><Types xmlns="http://schemas.openxmlformats.org/package/2006/content-types"><Default Extension="rels" ContentType="application/vnd.openxmlformats-package.relationships+xml"/><Default Extension="xml" ContentType="application/xml"/><Override PartName="/xl/workbook.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.sheet.main+xml"/><Override PartName="/xl/worksheets/sheet1.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml"/></Types>'],
    ['_rels/.rels', '<?xml version="1.0" encoding="UTF-8" standalone="yes"?><Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships"><Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument" Target="xl/workbook.xml"/></Relationships>'],
    ['xl/workbook.xml', '<?xml version="1.0" encoding="UTF-8" standalone="yes"?><workbook xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main" xmlns:r="http://schemas.openxmlformats.org/officeDocument/2006/relationships"><sheets><sheet name="Sheet1" sheetId="1" r:id="rId1"/></sheets></workbook>'],
    ['xl/_rels/workbook.xml.rels', '<?xml version="1.0" encoding="UTF-8" standalone="yes"?><Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships"><Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet" Target="worksheets/sheet1.xml"/></Relationships>'],
    ['xl/worksheets/sheet1.xml', sheet],
  ]
  const locals: Buffer[] = []
  const centrals: Buffer[] = []
  let offset = 0
  for (const [name, text] of files) {
    const nameBuf = Buffer.from(name, 'utf8')
    const data = Buffer.from(text, 'utf8')
    const crc = crc32(data)
    const local = Buffer.alloc(30)
    local.writeUInt32LE(0x04034b50, 0)
    local.writeUInt16LE(20, 4)
    local.writeUInt16LE(0x800, 6)
    local.writeUInt32LE(crc, 14)
    local.writeUInt32LE(data.length, 18)
    local.writeUInt32LE(data.length, 22)
    local.writeUInt16LE(nameBuf.length, 26)
    locals.push(local, nameBuf, data)
    const central = Buffer.alloc(46)
    central.writeUInt32LE(0x02014b50, 0)
    central.writeUInt16LE(20, 4)
    central.writeUInt16LE(20, 6)
    central.writeUInt16LE(0x800, 8)
    central.writeUInt32LE(crc, 16)
    central.writeUInt32LE(data.length, 20)
    central.writeUInt32LE(data.length, 24)
    central.writeUInt16LE(nameBuf.length, 28)
    central.writeUInt32LE(offset, 42)
    centrals.push(central, nameBuf)
    offset += local.length + nameBuf.length + data.length
  }
  const localBuf = Buffer.concat(locals)
  const centralBuf = Buffer.concat(centrals)
  const eocd = Buffer.alloc(22)
  eocd.writeUInt32LE(0x06054b50, 0)
  eocd.writeUInt16LE(files.length, 8)
  eocd.writeUInt16LE(files.length, 10)
  eocd.writeUInt32LE(centralBuf.length, 12)
  eocd.writeUInt32LE(localBuf.length, 16)
  return Buffer.concat([localBuf, centralBuf, eocd])
}

// ---------- 通用 ----------

/** 从新增员工弹窗的下拉里取第一个部门 / 职级名称，空库种子和迁移库的名称不一样，不能写死。 */
const firstDepAndRankName = async (page: Page) => {
  await page.goto('/staff')
  await page.getByRole('button', { name: '新增员工' }).click()
  await visibleDialog(page).waitFor()
  const depName = (await (await listboxOf(page, '部门')).first().innerText()).trim()
  // 再点一下 wrapper 收起下拉；Escape 会把整个弹窗关掉
  await item(page, '部门').locator('.el-select__wrapper').click()
  await page.waitForTimeout(300)
  const rankName = (await (await listboxOf(page, '职级')).first().innerText()).trim()
  await visibleDialog(page).getByRole('button', { name: '取消' }).click()
  return { depName, rankName }
}

/** 通过接口建一个上级为 admin 的员工：审批页只显示「我是他上级」的考勤。 */
const createStaffViaApi = async (page: Page, name: string) => {
  const dep = (await (await page.request.get('/api/depart/query/all?page=1&limit=1')).json()).msg[0]
  const rank = (await (await page.request.get('/api/rank/query/all?page=1&limit=1')).json()).msg[0]
  const res = await page.request.post('/api/staff/create', {
    data: {
      staff_name: name,
      identity_num: '1101011994' + String(Date.now()).slice(-8),
      sex_str: '男',
      birthday_str: '1996-06-06',
      nation: '汉',
      school: '示例大学',
      major: '软件工程',
      edu_level: '本科',
      base_salary: 12000,
      card_num: '6222000000000000',
      rank_id: rank.rank_id,
      dep_id: dep.dep_id,
      email: 'pipe' + Date.now() + '@example.com',
      phone: Number('138' + String(Date.now()).slice(-8)),
      entry_date_str: '2025-02-03',
      leader_staff_id: 'admin',
    },
  })
  const body = await res.json()
  expect(body.status, JSON.stringify(body)).toBe(2000)
  return { id: body.msg.staff_id as string, name: body.msg.staff_name as string }
}

// ---------- 用例 ----------

test('导入 Excel：选文件 → 成功 1 条 → 能搜到 → 删除', async ({ page }) => {
  test.setTimeout(60_000)
  const name = 'e2e导入' + Date.now()
  const { depName, rankName } = await firstDepAndRankName(page)
  const headers = ['员工姓名', '上级工号', '员工性别', '身份证号', '出生日期', '民族', '毕业院校', '毕业专业', '最高学历', '基本薪资', '银行卡号', '职位', '部门', '电子邮箱', '手机号', '入职日期']
  const values = [name, '', '女', '1101011991' + String(Date.now()).slice(-8), '1996-03-04', '汉', '示例大学', '软件工程', '本科', '12000', '6222000000000099', rankName, depName, 'imp' + Date.now() + '@example.com', '13900000009', '2024-07-01']
  await page.locator('.el-upload input[type=file]').setInputFiles({
    name: 'e2e-staff.xlsx',
    mimeType: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet',
    buffer: buildXlsx([headers, values]),
  })
  await toastHas(page, '成功1条')
  await search(page, name)
  await expect(page.getByRole('cell', { name, exact: true })).toBeVisible()
  await page.locator('.el-table__body tr').filter({ hasText: name }).getByRole('button', { name: '删除' }).click()
  await confirmBox(page)
})

test('通知 新增 → 详情 → 编辑 → 删除', async ({ page }) => {
  const title = 'e2e通知' + Date.now()
  const renamed = 'e2e通知改' + Date.now()
  await page.goto('/notifications')
  await page.getByRole('button', { name: '新增通知' }).click()
  await visibleDialog(page).waitFor()
  await fill(page, '标题', title)
  await pickFirst(page, '类型')
  await fillDate(page, '日期', '2026-12-01')
  await fill(page, '内容', 'e2e 通知正文')
  await save(page)
  await visibleDialog(page).waitFor({ state: 'hidden' })
  await search(page, title)
  await expect(page.getByRole('cell', { name: title, exact: true })).toBeVisible()

  await page.locator('.el-table__body tr').filter({ hasText: title }).getByRole('button', { name: '详情' }).click()
  await visibleDialog(page).waitFor()
  await page.keyboard.press('Escape')
  await page.waitForTimeout(400)

  await page.locator('.el-table__body tr').filter({ hasText: title }).getByRole('button', { name: '编辑' }).click()
  await visibleDialog(page).waitFor()
  await fill(page, '标题', renamed)
  await save(page)
  await visibleDialog(page).waitFor({ state: 'hidden' })
  await search(page, renamed)
  await expect(page.getByRole('cell', { name: renamed, exact: true })).toBeVisible()

  await page.locator('.el-table__body tr').filter({ hasText: renamed }).getByRole('button', { name: '删除' }).click()
  await confirmBox(page)
  await page.waitForTimeout(600)
  await search(page, renamed)
  await expect(page.locator('.el-table__body tr')).toHaveCount(0)
})

test('薪酬链：套账 → 上报考勤 → 审批通过 → 自动生成工资 → 发放', async ({ page }) => {
  test.setTimeout(120_000)
  const pipe = await createStaffViaApi(page, 'e2e流水线' + Date.now())
  const month = '2030-02'

  await page.goto('/salaries')
  await page.getByRole('button', { name: '新增套账' }).click()
  await visibleDialog(page).waitFor()
  await fill(page, '工号', pipe.id)
  await fill(page, '姓名', pipe.name)
  await fill(page, '基本工资', '8888')
  await save(page)
  await visibleDialog(page).waitFor({ state: 'hidden' })
  await search(page, pipe.id)
  await findRow(page, pipe.id)

  await page.goto('/attendance-records?create=1')
  await visibleDialog(page).waitFor()
  await fill(page, '工号', pipe.id)
  await fill(page, '姓名', pipe.name)
  await fill(page, '月份', month)
  await fill(page, '出勤天数', '20')
  await fill(page, '缺勤天数', '1')
  await fill(page, '加班天数', '2')
  await save(page)
  await visibleDialog(page).waitFor({ state: 'hidden' })

  await page.goto('/attendance')
  const pending = await findRow(page, month)
  await pending.getByRole('button', { name: '通过' }).click()
  await confirmBox(page)
  await toastHas(page, '通过成功')

  await page.goto('/attendance-records')
  await search(page, pipe.name)
  await expect(await findRow(page, month)).toContainText('已通过')

  await page.goto('/salary-records')
  const record = await findRow(page, pipe.id)
  await record.getByRole('button', { name: '发放' }).click()
  await confirmBox(page)
  await toastHas(page, '已发放')
  await expect(page.locator('.el-table__body tr').filter({ hasText: pipe.id }).first()).toContainText('已发放')

  // 清理：考勤、套账、员工；已发放的工资记录是流水，保留
  await page.goto('/attendance-records')
  await search(page, pipe.name)
  const record2 = page.locator('.el-table__body tr').filter({ hasText: month }).first()
  if (await record2.count()) {
    await record2.getByRole('button', { name: '删除' }).click()
    await confirmBox(page)
  }
  await page.goto('/salaries')
  await search(page, pipe.id)
  const salary = page.locator('.el-table__body tr').filter({ hasText: pipe.id }).first()
  if (await salary.count()) {
    await salary.getByRole('button', { name: '删除' }).click()
    await confirmBox(page)
  }
  await deleteStaffViaApi(page, pipe.id)
})

test('招聘 发布 → 详情 → 删除', async ({ page }) => {
  const job = 'e2e职位' + Date.now()
  await page.goto('/recruitments')
  await page.getByRole('button', { name: '发布职位' }).click()
  await visibleDialog(page).waitFor()
  await fill(page, '职位名称', job)
  await fill(page, '职位类型', '全职')
  await fill(page, '工作地点', '广州')
  await fill(page, '薪资范围', '10k-20k')
  await fill(page, '学历要求', '本科')
  await fill(page, '经验要求', '3年')
  await fill(page, '投递邮箱', 'hr' + Date.now() + '@example.com')
  await fill(page, '岗位描述', 'e2e 岗位')
  await save(page)
  await visibleDialog(page).waitFor({ state: 'hidden' })
  const row = page.locator('.el-table__body tr').filter({ hasText: job }).first()
  await row.waitFor()
  await row.getByRole('button', { name: '详情' }).click()
  await visibleDialog(page).waitFor()
  await page.keyboard.press('Escape')
  await page.waitForTimeout(400)
  await page.locator('.el-table__body tr').filter({ hasText: job }).getByRole('button', { name: '删除' }).click()
  await confirmBox(page)
  await page.waitForTimeout(600)
  await expect(page.locator('.el-table__body tr').filter({ hasText: job })).toHaveCount(0)
})

test('候选人 新增 → 删除', async ({ page }) => {
  const name = 'e2e候选人' + Date.now()
  await page.goto('/candidates')
  await page.getByRole('button', { name: '新增候选人' }).click()
  await visibleDialog(page).waitFor()
  await fill(page, '姓名', name)
  await fill(page, '应聘职位', '软件开发工程师')
  await save(page)
  await visibleDialog(page).waitFor({ state: 'hidden' })
  await search(page, name)
  const row = page.locator('.el-table__body tr').filter({ hasText: name }).first()
  await row.waitFor()
  await row.getByRole('button', { name: '删除' }).click()
  await confirmBox(page)
})

test('自助改密是真改：旧密码登录失败，新密码成功', async ({ page }) => {
  test.setTimeout(90_000)
  const name = 'e2e改密' + Date.now()
  const { identity } = await createStaffViaUi(page, name)
  await search(page, name)
  const staffId = (await page.locator('.el-table__body tr').first().locator('td').first().innerText()).trim()
  const newPassword = 'E2e' + String(Date.now()).slice(-6)

  await logout(page)
  await login(page, staffId, identity.slice(-6))
  await page.waitForURL('**/staff')
  await page.locator('.user-name').click()
  await page.locator('.el-dropdown-menu__item').filter({ hasText: '修改密码' }).click()
  await visibleDialog(page).waitFor()
  await fill(page, '新密码', newPassword)
  await fill(page, '确认密码', newPassword)
  await save(page)
  await toastHas(page, '密码已修改')

  await logout(page)
  await login(page, staffId, identity.slice(-6))
  await page.waitForTimeout(800)
  expect(page.url()).toContain('/login')

  await login(page, staffId, newPassword)
  await page.waitForURL('**/staff')

  // 清理
  await logout(page)
  await login(page, 'admin', 'admin1')
  await page.waitForURL('**/staff')
  await deleteStaffViaApi(page, staffId)
})

test('normal：页面上没有管理按钮，直接调接口也 403', async ({ page }) => {
  test.setTimeout(90_000)
  const name = 'e2e受限' + Date.now()
  const { identity } = await createStaffViaUi(page, name)
  await search(page, name)
  const staffId = (await page.locator('.el-table__body tr').first().locator('td').first().innerText()).trim()

  await logout(page)
  await login(page, staffId, identity.slice(-6))
  await page.waitForURL('**/staff')

  // 员工页：新增 / 导入 / 设为管理员 / 删除 都没有；编辑只在自己那一行
  await expect(page.getByRole('button', { name: '新增员工' })).toHaveCount(0)
  await expect(page.locator('button', { hasText: '导入 Excel' })).toHaveCount(0)
  await expect(page.getByRole('button', { name: '删除' })).toHaveCount(0)
  await expect(page.getByRole('button', { name: '设为管理员' })).toHaveCount(0)
  await search(page, name)
  await expect(page.getByRole('button', { name: '编辑' })).toHaveCount(1)
  await search(page, '李丽')
  await expect(page.locator('.el-table__body tr').first().getByRole('button', { name: '编辑' })).toHaveCount(0)

  // 通知页：没有新增 / 编辑 / 删除
  await page.goto('/notifications')
  await expect(page.getByRole('button', { name: '新增通知' })).toHaveCount(0)
  await expect(page.getByRole('button', { name: '删除' })).toHaveCount(0)

  // 审批页：有列表没有按钮；密码列表直接 403
  await page.goto('/attendance')
  await expect(page.getByRole('button', { name: '通过' })).toHaveCount(0)
  const denied = await page.request.get('/api/password/query/all?page=1&limit=1')
  expect(denied.status()).toBe(403)
  expect((await denied.json()).message).toContain('没有权限')
  const del = await page.request.delete('/api/staff/del/H14774')
  expect(del.status()).toBe(403)

  // 清理
  await logout(page)
  await login(page, 'admin', 'admin1')
  await page.waitForURL('**/staff')
  await deleteStaffViaApi(page, staffId)
})

test('supersys 菜单 6 项（需要预置 root 账号，没有就跳过）', async ({ page }) => {
  await login(page, 'root', 'root1')
  if (!page.url().includes('/staff')) {
    test.skip(true, '库里没有 root/root1 这个 supersys 账号')
  }
  const names = (await page.locator('.group-title > .el-menu > li').allInnerTexts()).map((t) => t.trim().split('\n')[0])
  expect(names).toEqual(['部门管理', '职级管理', '员工信息管理', '登陆密码管理', '角色权限管理', '消息中心'])
})

test('响应式：1366 / 768 / 375 三档都没有整体横向溢出', async ({ page }) => {
  await page.goto('/staff')
  for (const [width, height] of [
    [1366, 768],
    [768, 1024],
    [375, 812],
  ]) {
    await page.setViewportSize({ width, height })
    await page.waitForTimeout(400)
    const { scrollWidth, innerWidth } = await page.evaluate(() => ({
      scrollWidth: document.documentElement.scrollWidth,
      innerWidth: window.innerWidth,
    }))
    expect(scrollWidth, width + ' 宽').toBeLessThanOrEqual(innerWidth + 2)
  }
})
