import { expect, test } from '@playwright/test'

test('去掉一个权限动作并保存', async ({ page }) => {
  await page.goto('/authorities')
  await page.getByRole('button', { name: '编辑' }).first().click()

  const removeCheckbox = page.getByRole('checkbox', { name: '删除' })
  await expect(removeCheckbox).toBeChecked()
  await removeCheckbox.uncheck()

  await page.getByRole('button', { name: '保存' }).click()
  await expect(page.getByText('保存成功')).toBeVisible()
})
