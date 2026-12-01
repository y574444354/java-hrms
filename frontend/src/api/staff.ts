import { ApiError, http, type ApiResult } from './http'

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

/** go 版把空列表当 2001 返回，这里归一成空数组 */
async function asList(request: Promise<ApiResult<StaffRow[]>>): Promise<ApiResult<StaffRow[]>> {
  try {
    return await request
  } catch (e) {
    if (e instanceof ApiError && e.code === 2001) {
      return { status: 2001, total: 0, msg: [] }
    }
    throw e
  }
}

export function queryStaff(page: number, limit: number) {
  return asList(http.get<unknown, ApiResult<StaffRow[]>>('/staff/query/all', { params: { page, limit } }))
}

export function queryStaffByName(name: string, page: number, limit: number) {
  return asList(
    http.get<unknown, ApiResult<StaffRow[]>>('/staff/query_by_name/' + encodeURIComponent(name), {
      params: { page, limit },
    }),
  )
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

