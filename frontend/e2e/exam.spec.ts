import { expect, test } from '@playwright/test'

const CONTENT = JSON.stringify([
  { num: 1, title: '1+1=?', items: ['1', '2', '3'], ans: '2' },
  { num: 2, title: '2+2=?', items: ['3', '4'], ans: '4' },
])

test('作答两题对一题得 50 分，并在成绩页看到', async ({ page }) => {
  const stamp = Date.now()
  const name = 'e2e考试' + stamp

  const created = await page.request.post('/api/example/create', {
    data: { name, date: '2026-12-01', describe: 'e2e', limit: 30, content: CONTENT },
  })
  expect(created.ok()).toBeTruthy()

  const list = await page.request.get('/api/example/query/' + encodeURIComponent(name))
  const body = await list.json()
  const id = body.msg[0].id as number

  await page.goto('/exams/' + id + '/take')
  await expect(page.getByText('1+1=?')).toBeVisible()

  // Element Plus 的原生 radio 是不可见的，点可见的文字标签
  await page.locator('.question').filter({ hasText: '1+1=?' }).getByText('2', { exact: true }).click()
  await page.locator('.question').filter({ hasText: '2+2=?' }).getByText('3', { exact: true }).click()
  await page.getByRole('button', { name: '交卷' }).click()

  await expect(page.getByText('得分：50')).toBeVisible()

  await page.getByRole('button', { name: '查看成绩' }).click()
  await expect(page.getByRole('cell', { name, exact: true })).toBeVisible()
})
