import { expect, type Page } from '@playwright/test'

/** 按表单项的 label 精确找（label 文本完全相等，避免「工号」命中「上级工号」）。 */
export const item = (page: Page, label: string) =>
  page.locator('.el-dialog .el-form-item').filter({
    has: page.locator('.el-form-item__label', { hasText: new RegExp('^' + label + '$') }),
  })

export const fill = async (page: Page, label: string, value: string) => {
  await item(page, label).locator('input, textarea').first().fill(value)
}

export const fillDate = async (page: Page, label: string, value: string) => {
  await item(page, label).locator('input').fill(value)
  await item(page, label).locator('input').press('Enter')
}

/**
 * 用输入框的 aria-controls 找到「本次打开」的 listbox。
 * 上一个下拉淡出的 ~200ms 里它仍算可见，getByRole('option').first() 会命中它，点击一直等。
 */
export const listboxOf = async (page: Page, label: string) => {
  const input = item(page, label).locator('input').first()
  await item(page, label).locator('.el-select__wrapper').click()
  await expect(input).toHaveAttribute('aria-expanded', 'true')
  const id = await input.getAttribute('aria-controls')
  return page.locator('[id="' + id + '"] [role=option]')
}

export const pickFirst = async (page: Page, label: string) => {
  const options = await listboxOf(page, label)
  await options.first().click()
}

/** 取可见的最后一个：详情弹窗和表单弹窗会同时在 DOM 里。 */
export const visibleDialog = (page: Page) => page.locator('.el-dialog:visible').last()

export const save = async (page: Page) => {
  await visibleDialog(page).getByRole('button', { name: '保存' }).click()
}

export const confirmBox = async (page: Page) => {
  const box = page.locator('.el-message-box')
  await box.waitFor()
  await box.locator('.el-button--primary').click()
}

export const toastHas = async (page: Page, text: string) => {
  const toast = page.locator('.el-message').filter({ hasText: text }).first()
  await toast.waitFor({ timeout: 8000 })
  return (await toast.innerText()).trim()
}

export const search = async (page: Page, keyword: string) => {
  await page.locator('input[placeholder*="搜索"]').first().fill(keyword)
  await page.getByRole('button', { name: '查询' }).click()
  await page.waitForTimeout(500)
}

/** 列表按 id 升序，新建的记录往往在最后一页。 */
export const goLastPage = async (page: Page) => {
  for (let i = 0; i < 30; i++) {
    const next = page.locator('.el-pagination button.btn-next')
    if (!(await next.count()) || (await next.isDisabled())) break
    await next.click()
    await page.waitForTimeout(300)
  }
}

export const findRow = async (page: Page, text: string) => {
  // 先等第一屏渲染出来再数行，否则接口还没回来就误判成「没有」跑去翻最后一页
  await page.locator('.el-table__body tr, .el-table__empty-text').first().waitFor({ timeout: 8000 }).catch(() => {})
  const row = page.locator('.el-table__body tr').filter({ hasText: text }).first()
  if (await row.count()) return row
  await goLastPage(page)
  await row.waitFor({ timeout: 8000 })
  return row
}

export const logout = async (page: Page) => {
  await page.locator('.user-name').click()
  await page.locator('.el-dropdown-menu__item').filter({ hasText: '退出登录' }).click()
  await page.waitForURL('**/login')
}

export const login = async (page: Page, id: string, password: string) => {
  // 已登录时 /login 会被路由守卫弹回 /staff，先退掉再登
  await page.goto('/staff')
  if (await page.locator('.user-name').count()) await logout(page)
  await page.goto('/login')
  await page.getByRole('textbox', { name: '工号' }).fill(id)
  await page.getByRole('textbox', { name: '密码' }).fill(password)
  await page.getByRole('textbox', { name: '分公司' }).fill('C001')
  await page.getByRole('button', { name: '登录' }).click()
  await page.waitForTimeout(1000)
}



/** 新增一个员工并把弹窗关掉；返回姓名和身份证号（账号密码 = 身份证后六位）。 */
export const createStaffViaUi = async (page: Page, name: string) => {
  const identity = '1101011990' + String(Date.now()).slice(-8)
  await page.goto('/staff')
  await page.getByRole('button', { name: '新增员工' }).click()
  await visibleDialog(page).waitFor()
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
  await fillDate(page, '生日', '1995-05-20')
  await fillDate(page, '入职日期', '2025-01-06')
  await save(page)
  await visibleDialog(page).waitFor({ state: 'hidden' })
  return { name, identity }
}

export const deleteStaffViaApi = async (page: Page, staffId: string) => {
  const res = await page.request.delete('/api/staff/del/' + staffId)
  expect((await res.json()).status).toBe(2000)
}
