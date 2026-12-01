import { http, listOrEmpty } from './http'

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

export function listDepartments() {
  return listOrEmpty(http.get<DepartmentRow[]>('/depart/query/all'))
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
  return listOrEmpty(http.get<RankRow[]>('/rank/query/all'))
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
