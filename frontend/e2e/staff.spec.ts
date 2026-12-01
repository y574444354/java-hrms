import { expect, test } from '@playwright/test'

/** Element Plus 的表单项不是 label/for 关联，按表单项文本定位更稳。 */
function field(dialog: ReturnType<typeof test.info> extends never ? never : any, label: string) {
  return dialog.locator('.el-form-item').filter({ hasText: label })
}

test('新增员工后能搜到', async ({ page }) => {
  const name = 'e2e员工' + Date.now()
  const identity = '11010119900101' + String(Date.now()).slice(-4)

  await page.goto('/staff')
  await page.getByRole('button', { name: '新增员工' }).click()

  const dialog = page.getByRole('dialog')
  await field(dialog, '姓名').locator('input').fill(name)
  await field(dialog, '身份证').locator('input').fill(identity)
  await field(dialog, '邮箱').locator('input').fill('e2e' + Date.now() + '@example.com')
  await field(dialog, '毕业院校').locator('input').fill('示例大学')
  await field(dialog, '专业').locator('input').fill('软件工程')
  await field(dialog, '银行卡号').locator('input').fill('6222000000000000')

  // Element Plus 的下拉要点击外层 wrapper，命中内部 input 会被浮层挡住
  await field(dialog, '部门').locator('.el-select__wrapper').click()
  await page.getByRole('option', { name: '技术部' }).click()
  await field(dialog, '职级').locator('.el-select__wrapper').click()
  await page.getByRole('option', { name: 'P5' }).click()

  await page.getByRole('button', { name: '保存' }).click()
  await expect(page.getByText('保存成功')).toBeVisible()

  await page.getByPlaceholder('按姓名搜索').fill(name)
  await page.getByRole('button', { name: '查询' }).click()
  await expect(page.getByRole('cell', { name, exact: true })).toBeVisible()
})
