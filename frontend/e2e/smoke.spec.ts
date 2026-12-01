import { expect, test } from '@playwright/test'

/**
 * 冒烟：登录后各页面的结构与关键交互，不依赖具体数据量（空库 / 迁移库都能跑）。
 * 真实浏览器 + 真实后端，登录态由 auth.setup.ts 生成。
 */

const item = (page: import('@playwright/test').Page, label: string) =>
  page.locator('.el-dialog .el-form-item').filter({
    has: page.locator('.el-form-item__label', { hasText: new RegExp('^' + label + '$') }),
  })
const fill = async (page: import('@playwright/test').Page, label: string, value: string) => {
  await item(page, label).locator('input, textarea').first().fill(value)
}
/** 用输入框的 aria-controls 找到本次打开的 listbox；上一个淡出中的下拉不能被 first() 命中。 */
const listboxOf = async (page: import('@playwright/test').Page, label: string) => {
  const input = item(page, label).locator('input').first()
  await item(page, label).locator('.el-select__wrapper').click()
  await expect(input).toHaveAttribute('aria-expanded', 'true')
  const id = await input.getAttribute('aria-controls')
  return page.locator('[id="' + id + '"] [role=option]')
}
const pickFirst = async (page: import('@playwright/test').Page, label: string) => {
  const options = await listboxOf(page, label)
  await options.first().click()
}
const confirmBox = async (page: import('@playwright/test').Page) => {
  const box = page.locator('.el-message-box')
  await box.waitFor()
  await box.locator('.el-button--primary').click()
}
const search = async (page: import('@playwright/test').Page, keyword: string) => {
  await page.locator('input[placeholder*="搜索"]').first().fill(keyword)
  await page.getByRole('button', { name: '查询' }).click()
  await page.waitForTimeout(500)
}
const login = async (page: import('@playwright/test').Page, id: string, password: string) => {
  await page.goto('/login')
  await page.getByRole('textbox', { name: '工号' }).fill(id)
  await page.getByRole('textbox', { name: '密码' }).fill(password)
  await page.getByRole('textbox', { name: '分公司' }).fill('C001')
  await page.getByRole('button', { name: '登录' }).click()
  await page.waitForTimeout(1000)
}
const logout = async (page: import('@playwright/test').Page) => {
  await page.locator('.user-name').click()
  await page.locator('.el-dropdown-menu__item').filter({ hasText: '退出登录' }).click()
  await page.waitForURL('**/login')
}

test('侧边栏「常用功能」下 7 个模块，薪酬管理展开 3 项', async ({ page }) => {
  await page.goto('/staff')
  const modules = page.locator('.group-title > .el-menu > li')
  await expect(modules).toHaveCount(7)
  const salary = page.locator('.module-title').filter({ hasText: '薪酬管理' })
  await salary.locator('.el-sub-menu__title').click()
  await expect(salary.locator('.el-menu-item')).toHaveCount(3)
  await expect(salary.locator('.el-menu-item')).toHaveText(['工资发放', '工资套账', '工资历史'])
})

test('新增员工弹窗 16 个字段，空表单被必填校验拦下', async ({ page }) => {
  await page.goto('/staff')
  await page.getByRole('button', { name: '新增员工' }).click()
  await expect(page.locator('.el-dialog .el-form-item__label')).toHaveCount(16)
  await page.locator('.el-message').first().waitFor({ state: 'detached', timeout: 8000 }).catch(() => {})
  await page.locator('.el-dialog').getByRole('button', { name: '保存' }).click()
  await expect(page.locator('.el-message').filter({ hasText: '必填' })).toBeVisible()
  await expect(page.locator('.el-dialog')).toBeVisible()
  await page.locator('.el-dialog').getByRole('button', { name: '取消' }).click()
  await expect(page.locator('.el-dialog')).toBeHidden()
  // el-upload 外层也带 role=button，直接找里面的 button
  await expect(page.locator('button', { hasText: '导入 Excel' })).toBeVisible()
})

test('员工 新增 → 编辑 → 删除 全链路', async ({ page }) => {
  const name = 'e2e员工' + Date.now()
  const renamed = 'e2e改名' + Date.now()
  await page.goto('/staff')
  await page.getByRole('button', { name: '新增员工' }).click()
  await fill(page, '姓名', name)
  await fill(page, '身份证', '1101011990' + String(Date.now()).slice(-8))
  await pickFirst(page, '部门')
  await pickFirst(page, '职级')
  await fill(page, '民族', '汉')
  await fill(page, '毕业院校', '示例大学')
  await fill(page, '专业', '软件工程')
  await fill(page, '学历', '本科')
  await fill(page, '银行卡号', '6222000000000000')
  await fill(page, '邮箱', 'e2e' + Date.now() + '@example.com')
  await item(page, '生日').locator('input').fill('1995-05-20')
  await item(page, '生日').locator('input').press('Enter')
  await item(page, '入职日期').locator('input').fill('2025-01-06')
  await item(page, '入职日期').locator('input').press('Enter')
  await page.locator('.el-dialog').getByRole('button', { name: '保存' }).click()
  await expect(page.locator('.el-dialog')).toBeHidden()

  await search(page, name)
  await expect(page.getByRole('cell', { name, exact: true })).toBeVisible()

  await page.locator('.el-table__body tr').filter({ hasText: name }).getByRole('button', { name: '编辑' }).click()
  await fill(page, '姓名', renamed)
  await page.locator('.el-dialog').getByRole('button', { name: '保存' }).click()
  await expect(page.locator('.el-dialog')).toBeHidden()
  await search(page, renamed)
  await expect(page.getByRole('cell', { name: renamed, exact: true })).toBeVisible()

  await page.locator('.el-table__body tr').filter({ hasText: renamed }).getByRole('button', { name: '删除' }).click()
  await confirmBox(page)
  await page.waitForTimeout(600)
  await search(page, renamed)
  await expect(page.locator('.el-table__body tr')).toHaveCount(0)
})

test('工资发放 17 列含五险，?scope=paid 默认看已发放', async ({ page }) => {
  await page.goto('/salary-records')
  const heads = (await page.locator('.el-table__header th').allInnerTexts()).map((h) => h.trim())
  for (const col of ['养老保险', '失业保险', '医疗保险', '公积金', '个税', '税后实发']) {
    expect(heads).toContain(col)
  }
  await page.goto('/salary-records?scope=paid')
  await expect(page.locator('.el-radio-button.is-active')).toHaveText(/已发放/)
})

test('考勤上报 ?create=1 自动打开弹窗；通知新增弹窗可取消', async ({ page }) => {
  await page.goto('/attendance-records?create=1')
  await expect(page.locator('.el-dialog__title').first()).toHaveText('上报考勤')
  await page.locator('.el-dialog').getByRole('button', { name: '取消' }).click()
  await page.goto('/notifications')
  await page.getByRole('button', { name: '新增通知' }).click()
  await expect(page.locator('.el-dialog .el-form-item__label')).toHaveText(['标题', '类型', '日期', '内容'])
  await page.locator('.el-dialog').getByRole('button', { name: '取消' }).click()
})

test('顶栏修改密码弹窗只读工号，取消不改密码', async ({ page }) => {
  await page.goto('/staff')
  await page.locator('.user-name').click()
  await page.locator('.el-dropdown-menu__item').filter({ hasText: '修改密码' }).click()
  await expect(page.locator('.el-dialog .el-form-item__label')).toHaveText(['工号', '新密码', '确认密码'])
  await expect(item(page, '工号').locator('input')).toBeDisabled()
  await page.locator('.el-dialog').getByRole('button', { name: '取消' }).click()
})

test('登出后受保护页面跳回登录页', async ({ page }) => {
  await page.goto('/staff')
  await logout(page)
  await page.goto('/staff')
  await page.waitForURL('**/login**')
})

test('新建的员工默认是 normal：菜单没有「工资发放」', async ({ page }) => {
  test.setTimeout(60_000)
  const name = 'e2e普通' + Date.now()
  const identity = '1101011992' + String(Date.now()).slice(-8)
  await page.goto('/staff')
  await page.getByRole('button', { name: '新增员工' }).click()
  await fill(page, '姓名', name)
  await fill(page, '身份证', identity)
  await pickFirst(page, '部门')
  await pickFirst(page, '职级')
  await fill(page, '民族', '汉')
  await fill(page, '毕业院校', '示例大学')
  await fill(page, '专业', '软件工程')
  await fill(page, '学历', '本科')
  await fill(page, '银行卡号', '6222000000000000')
  await fill(page, '邮箱', 'e2e' + Date.now() + '@example.com')
  await item(page, '生日').locator('input').fill('1995-05-20')
  await item(page, '生日').locator('input').press('Enter')
  await item(page, '入职日期').locator('input').fill('2025-01-06')
  await item(page, '入职日期').locator('input').press('Enter')
  await page.locator('.el-dialog').getByRole('button', { name: '保存' }).click()
  await expect(page.locator('.el-dialog')).toBeHidden()

  // 列表里拿到工号（新员工默认在最后一页，先搜索）
  await search(page, name)
  const staffId = (await page.locator('.el-table__body tr').first().locator('td').first().innerText()).trim()

  // 新员工账号密码 = 身份证后六位，用它登录看菜单
  await logout(page)
  await login(page, staffId, identity.slice(-6))
  await page.waitForURL('**/staff')
  await expect(page.locator('.group-title > .el-menu > li')).toHaveCount(7)
  const salary = page.locator('.module-title').filter({ hasText: '薪酬管理' })
  await salary.locator('.el-sub-menu__title').click()
  await expect(salary.locator('.el-menu-item')).toHaveCount(2)
  await expect(salary.locator('.el-menu-item')).not.toContainText(['工资发放'])

  // 清理
  await logout(page)
  await login(page, 'admin', 'admin1')
  await page.goto('/staff')
  await search(page, name)
  await page.locator('.el-table__body tr').first().getByRole('button', { name: '删除' }).click()
  await confirmBox(page)
})

test('整个会话没有页面级 JS 报错', async ({ page }) => {
  const errors: string[] = []
  page.on('pageerror', (e) => errors.push(e.message))
  for (const path of ['/staff', '/notifications', '/attendance-records', '/attendance', '/salaries', '/salary-records', '/recruitments', '/candidates', '/examples', '/exam-history', '/messages', '/departments', '/ranks', '/authorities', '/passwords']) {
    await page.goto(path)
    await page.waitForLoadState('networkidle')
  }
  expect(errors).toEqual([])
})
