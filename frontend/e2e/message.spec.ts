import { expect, test } from '@playwright/test'

test('紧急通知会出现在消息中心，并且能标记已读', async ({ page }) => {
  const title = 'e2e紧急通知' + Date.now()

  const created = await page.request.post('/api/notification/create', {
    data: { notice_title: title, notice_content: '演练', type: '紧急通知', date: '2026-12-01' },
  })
  expect(created.ok()).toBeTruthy()

  await page.goto('/messages')
  await expect(page.getByRole('cell', { name: title, exact: true })).toBeVisible()

  const row = page.getByRole('row').filter({ hasText: title })
  await row.getByRole('button', { name: '标记已读' }).click()
  await expect(row.getByText('已读')).toBeVisible()
})
