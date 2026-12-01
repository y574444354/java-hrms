import { expect, test } from '@playwright/test'

import { createStaffViaUi, search } from './helpers'

// 原来写死了「技术部 / P5」两个种子数据里的名字，迁移库里的部门职级不叫这个；
// 改成下拉里有什么选什么，空库和迁移库都能跑
test('新增员工后能搜到', async ({ page }) => {
  const name = 'e2e员工' + Date.now()
  await createStaffViaUi(page, name)
  await search(page, name)
  await expect(page.getByRole('cell', { name, exact: true })).toBeVisible()
})
