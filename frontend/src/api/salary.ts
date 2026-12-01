import { http, type ApiResult } from './http'

export interface SalaryRow {
  id?: number
  salary_id: string
  staff_id: string
  staff_name: string
  base: number
  subsidy: number
  bonus: number
  commission: number
  other: number
  /** 1 缴纳五险一金 / 2 不缴纳 */
  fund: number
}

export interface SalaryRecordRow {
  id: number
  salary_record_id: string
  staff_id: string
  staff_name: string
  base: number
  subsidy: number
  bonus: number
  commission: number
  other: number
  overtime: number
  pension_insurance: number
  unemployment_insurance: number
  medical_insurance: number
  housing_fund: number
  tax: number
  total: number
  /** 1 未发放 / 2 已发放 */
  is_pay: number
  salary_date: string
}

export function listSalaries(page: number, limit: number) {
  return http.get<unknown, ApiResult<SalaryRow[]>>('/salary/query/all', { params: { page, limit } })
}

export function querySalaryByStaff(staffId: string, page: number, limit: number) {
  return http.get<unknown, ApiResult<SalaryRow[]>>('/salary/query/' + encodeURIComponent(staffId), {
    params: { page, limit },
  })
}

export function createSalary(dto: Partial<SalaryRow>) {
  return http.post('/salary/create', dto)
}

export function updateSalary(dto: Partial<SalaryRow>) {
  return http.post('/salary/edit', dto)
}

export function deleteSalary(salaryId: string) {
  return http.delete('/salary/delete/' + salaryId)
}

/** paid=true 只看已发放（query_history），false 看全部 */
export function listSalaryRecords(paid: boolean, page: number, limit: number) {
  const url = paid ? '/salary_record/query_history/all' : '/salary_record/query/all'
  return http.get<unknown, ApiResult<SalaryRecordRow[]>>(url, { params: { page, limit } })
}

export function paySalaryRecord(id: number) {
  return http.get('/salary_record/pay_salary_record_by_id/' + id)
}
