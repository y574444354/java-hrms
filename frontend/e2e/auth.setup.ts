import { test as setup, expect } from '@playwright/test'

/** 登录一次，把 cookie 存下来给其它用例复用。 */
setup('登录并保存会话', async ({ page }) => {
  await page.goto('/login')
  await page.getByPlaceholder('admin').fill('admin')
  await page.getByPlaceholder('admin1').fill('admin1')
  await page.getByPlaceholder('C001').fill('C001')
  await page.getByRole('button', { name: '登录' }).click()

  await expect(page).toHaveURL(/\/staff$/)
  await expect(page.getByRole('button', { name: '新增员工' })).toBeVisible()

  await page.context().storageState({ path: 'e2e/.auth/user.json' })
})
