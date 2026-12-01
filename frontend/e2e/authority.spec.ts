import { expect, test } from '@playwright/test'

import { login } from './helpers'

test('去掉一个权限动作并保存', async ({ page }) => {
  // 角色权限只有 supersys 能碰，默认登录态是 sys
  await login(page, 'root', 'root1')
  await page.waitForURL('**/staff')

  // 自己造一条带「删除」的明细，不依赖库里已有数据（迁移库的第一条可能本来就没有 delete）
  const model = 'e2e_' + Date.now()
  const created = await page.request.post('/api/authority/create', {
    data: { user_type: 'normal', model, name: 'E2E权限页', authority_content: 'create|delete|update|query' },
  })
  expect((await created.json()).status).toBe(2000)

  await page.goto('/authorities')
  await page.locator('.toolbar .el-select').click()
  await page.getByRole('option', { name: '普通员工' }).click()
  const row = page.locator('.el-table__body tr').filter({ hasText: model })
  await row.getByRole('button', { name: '编辑' }).click()

  const dialog = page.getByRole('dialog')
  const removeCheckbox = dialog.getByRole('checkbox', { name: '删除' })
  await expect(removeCheckbox).toBeChecked()
  // Element Plus 把原生 checkbox 藏起来，点文字标签才生效
  await dialog.getByText('删除', { exact: true }).click()
  await expect(removeCheckbox).not.toBeChecked()

  await page.getByRole('button', { name: '保存' }).click()
  await expect(page.getByText('保存成功')).toBeVisible()
  await expect(row).not.toContainText('delete')
})
