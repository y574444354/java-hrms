import { expect, test } from '@playwright/test'

const routes = [
  ['/staff', '新增员工'],
  ['/departments', '新增部门'],
  ['/ranks', '新增职级'],
  ['/notifications', '新增通知'],
  ['/recruitments', '发布职位'],
  ['/candidates', '新增候选人'],
  ['/salaries', '新增套账'],
  ['/salary-records', '刷新'],
  ['/attendance-records', '上报考勤'],
  ['/examples', '新增考试'],
  ['/authorities', '新增权限'],
  ['/passwords', '查询'],
  ['/exam-history', '刷新'],
  ['/messages', '刷新'],
  ['/attendance', '刷新'],
]

test.describe('十五个路由都能打开', () => {
  for (const [path, anchor] of routes) {
    test(path, async ({ page }) => {
      const errors: string[] = []
      page.on('pageerror', (e) => errors.push(e.message))

      await page.goto(path)
      await expect(page.getByRole('button', { name: anchor })).toBeVisible()
      expect(errors, '页面不应有未捕获异常').toEqual([])
    })
  }
})

test('未知路径显示 404 页', async ({ page }) => {
  await page.goto('/no-such-page')
  await expect(page.getByText('这个页面不存在')).toBeVisible()
})
