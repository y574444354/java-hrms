import { expect, test } from '@playwright/test'

// 未登录上下文
test.use({ storageState: { cookies: [], origins: [] } })

test('密码错误时显示后端返回的错误', async ({ page }) => {
  await page.goto('/login')
  await page.getByRole('textbox', { name: '工号' }).fill('admin')
  await page.getByRole('textbox', { name: '密码' }).fill('wrong')
  await page.getByRole('textbox', { name: '分公司' }).fill('C001')
  await page.getByRole('button', { name: '登录' }).click()

  await expect(page.getByText('check fail')).toBeVisible()
  await expect(page).toHaveURL(/\/login$/)
})

test('未登录访问受保护页会被送回登录页', async ({ page }) => {
  await page.goto('/staff')
  await expect(page).toHaveURL(/\/login\?redirect=/)
})
