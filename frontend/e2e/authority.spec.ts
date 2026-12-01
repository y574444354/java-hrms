import { expect, test } from '@playwright/test'

test('去掉一个权限动作并保存', async ({ page }) => {
  await page.goto('/authorities')
  await page.getByRole('button', { name: '编辑' }).first().click()

  const dialog = page.getByRole('dialog')
  const removeCheckbox = page.getByRole('checkbox', { name: '删除' })
  await expect(removeCheckbox).toBeChecked()
  // Element Plus 把原生 checkbox 藏起来，点文字标签才生效
  await dialog.getByText('删除', { exact: true }).click()
  await expect(removeCheckbox).not.toBeChecked()

  await page.getByRole('button', { name: '保存' }).click()
  await expect(page.getByText('保存成功')).toBeVisible()
})
