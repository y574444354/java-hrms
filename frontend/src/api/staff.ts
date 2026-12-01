import { http, type ApiResult } from './http'

export interface StaffRow {
  id?: number
  staff_id: string
  staff_name: string
  leader_staff_id?: string
  leader_name?: string
  birthday?: string
  identity_num?: string
  sex?: number
  nation?: string
  school?: string
  major?: string
  edu_level?: string
  base_salary?: number
  card_num?: string
  rank_id?: string
  dep_id?: string
  email?: string
  phone?: number
  entry_date?: string
  dep_name?: string
  rank_name?: string
  user_type_name?: string
}

export interface Option {
  id: string
  name: string
}

export function queryStaff(page: number, limit: number) {
  return http.get<unknown, ApiResult<StaffRow[]>>('/staff/query/all', { params: { page, limit } })
}

export function queryStaffByName(name: string, page: number, limit: number) {
  return http.get<unknown, ApiResult<StaffRow[]>>('/staff/query_by_name/' + encodeURIComponent(name), {
    params: { page, limit },
  })
}

export function createStaff(dto: Record<string, unknown>) {
  return http.post<unknown, ApiResult<StaffRow>>('/staff/create', dto)
}

export function updateStaff(dto: Record<string, unknown>) {
  return http.post('/staff/edit', dto)
}

export function deleteStaff(staffId: string) {
  return http.delete('/staff/del/' + staffId)
}

export function queryDepartments() {
  return http.get<unknown, ApiResult<{ dep_id: string; dep_name: string }[]>>('/depart/query/all')
}

export function queryRanks() {
  return http.get<unknown, ApiResult<{ rank_id: string; rank_name: string }[]>>('/rank/query/all')
}
