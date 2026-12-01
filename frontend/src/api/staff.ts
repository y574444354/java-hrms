import { http, listOrEmpty } from './http'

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

export function queryStaff(page: number, limit: number) {
  return listOrEmpty(http.get<StaffRow[]>('/staff/query/all', { params: { page, limit } }))
}

export function queryStaffByName(name: string, page: number, limit: number) {
  return listOrEmpty(
    http.get<StaffRow[]>('/staff/query_by_name/' + encodeURIComponent(name), {
      params: { page, limit },
    }),
  )
}

export function createStaff(dto: Record<string, unknown>) {
  return http.post<StaffRow>('/staff/create', dto)
}

/** 上传 xlsx 导入员工（go 版的路径也叫 excel_export）。 */
export function importStaffExcel(file: File) {
  const data = new FormData()
  data.append('excel_staffs', file)
  return http.post<string>('/staff/excel_export', data)
}

export function updateStaff(dto: Record<string, unknown>) {
  return http.post('/staff/edit', dto)
}

export function deleteStaff(staffId: string) {
  return http.delete('/staff/del/' + staffId)
}

