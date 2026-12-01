import { http, type ApiResult } from './http'

export interface PasswordRow {
  id: number
  staff_id: string
  staff_name: string
  /** MD5 摘要，不是明文 */
  password: string
}

export function listPasswords(page: number, limit: number) {
  return http.get<PasswordRow[]>('/password/query/all', { params: { page, limit } })
}

export function searchPasswords(staffId: string, page: number, limit: number) {
  return http.get<PasswordRow[]>('/password/query/' + encodeURIComponent(staffId), { params: { page, limit } })
}

export function resetPassword(staffId: string, password: string) {
  return http.post('/password/edit', { staff_id: staffId, password })
}
