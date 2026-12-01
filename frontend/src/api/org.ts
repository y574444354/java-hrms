import { ApiError, http, type ApiResult } from './http'

export interface DepartmentRow {
  id?: number
  dep_id: string
  dep_name: string
  dep_describe?: string
}

export interface RankRow {
  id?: number
  rank_id: string
  rank_name: string
}

/**
 * go 版把「空列表」当成 2001 返回（不是错误，是约定）。
 * 列表统一在这里归一成空数组，页面就不用区分 2000 / 2001。
 */
async function asList<T>(request: Promise<ApiResult<T[]>>): Promise<ApiResult<T[]>> {
  try {
    return await request
  } catch (e) {
    if (e instanceof ApiError && e.code === 2001) {
      return { status: 2001, total: 0, msg: [] }
    }
    throw e
  }
}

export function listDepartments() {
  return asList(http.get<unknown, ApiResult<DepartmentRow[]>>('/depart/query/all'))
}

export function createDepartment(dto: Partial<DepartmentRow>) {
  return http.post('/depart/create', dto)
}

export function updateDepartment(dto: Partial<DepartmentRow>) {
  return http.post('/depart/edit', dto)
}

export function deleteDepartment(depId: string) {
  return http.delete('/depart/del/' + depId)
}

export function listRanks() {
  return asList(http.get<unknown, ApiResult<RankRow[]>>('/rank/query/all'))
}

export function createRank(dto: Partial<RankRow>) {
  return http.post('/rank/create', dto)
}

export function updateRank(dto: Partial<RankRow>) {
  return http.post('/rank/edit', dto)
}

export function deleteRank(rankId: string) {
  return http.delete('/rank/del/' + rankId)
}
