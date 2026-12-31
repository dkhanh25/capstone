import type { Page } from '@playwright/test'

export async function selectEvidence(page: Page) {
  await page.getByRole('button', { name: /v8/ }).click()
  await page.getByRole('button', { name: 'Chọn để phân tích' }).click()
  await page.getByRole('radio', { name: /v8/ }).waitFor()
  await page.getByRole('button', { name: 'Chọn tiêu chí', exact: true }).click()
}
