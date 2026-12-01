import { expect, test } from '@playwright/test'

// 登录态是 sys（admin）：supersys 专页要显示「没有权限」，其余按锚点按钮判断
const FORBIDDEN = '没有权限：此页面仅超级管理员可用'
const routes: [string, string][] = [
  ['/staff', '新增员工'],
  ['/departments', '部门名称'],
  ['/ranks', '职级名称'],
  ['/notifications', '新增通知'],
  ['/recruitments', '发布职位'],
  ['/candidates', '新增候选人'],
  ['/salaries', '新增套账'],
  ['/salary-records', '刷新'],
  ['/attendance-records', '上报考勤'],
  ['/examples', '新增考试'],
  ['/authorities', FORBIDDEN],
  ['/passwords', FORBIDDEN],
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
      if (anchor === FORBIDDEN) {
        await expect(page.getByText(FORBIDDEN)).toBeVisible()
      } else if (anchor === '部门名称' || anchor === '职级名称') {
        // 组织架构 sys 只读：表格能看，写按钮不出现
        await expect(page.getByRole('columnheader', { name: anchor })).toBeVisible()
        await expect(page.locator('.el-table__body button')).toHaveCount(0)
        await expect(page.locator('.toolbar button')).toHaveCount(0)
      } else {
        await expect(page.getByRole('button', { name: anchor })).toBeVisible()
      }
      expect(errors, '页面不应有未捕获异常').toEqual([])
    })
  }
})

test('未知路径显示 404 页', async ({ page }) => {
  await page.goto('/no-such-page')
  await expect(page.getByText('这个页面不存在')).toBeVisible()
})
