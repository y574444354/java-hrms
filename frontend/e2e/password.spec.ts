import { expect, test } from '@playwright/test'

import { login } from './helpers'

test('给员工重置密码', async ({ page }) => {
  // 角色权限 / 密码列表只有 supersys 能碰，默认登录态是 sys
  await login(page, 'root', 'root1')
  await page.waitForURL('**/staff')
  const stamp = Date.now()
  const staffName = '改密' + stamp

  // 用同源接口造一个员工（会自动建账号），playwright 的 request 共享浏览器 cookie
  const created = await page.request.post('/api/staff/create', {
    data: {
      staff_name: staffName,
      leader_staff_id: 'admin',
      birthday_str: '1995-05-20',
      identity_num: '11010119950520' + String(stamp).slice(-4),
      sex_str: '男',
      nation: '汉',
      school: '示例大学',
      major: '软件工程',
      edu_level: '本科',
      base_salary: 12000,
      card_num: '622200' + String(stamp).slice(-10),
      rank_id: 'R001',
      dep_id: 'D001',
      email: 'pwd' + stamp + '@example.com',
      phone: 13900000000,
      entry_date_str: '2024-07-01',
    },
  })
  expect(created.ok()).toBeTruthy()
  const body = await created.json()
  const staffId = body.msg.staff_id as string

  await page.goto('/passwords')
  await page.getByPlaceholder('按工号搜索').fill(staffId)
  await page.getByRole('button', { name: '查询' }).click()
  await expect(page.getByRole('cell', { name: staffName, exact: true })).toBeVisible()

  await page.getByRole('button', { name: '重置密码' }).click()
  await page.getByRole('dialog').getByPlaceholder('至少 6 位').fill('brandnew123')
  await page.getByRole('button', { name: '保存' }).click()
  await expect(page.getByText('保存成功')).toBeVisible()
})
