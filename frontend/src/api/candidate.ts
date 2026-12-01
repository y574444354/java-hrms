import { http, type ApiResult } from './http'

export interface CandidateRow {
  id?: number
  candidate_id: string
  staff_id?: string
  name: string
  job_name: string
  edu_level?: string
  major?: string
  experience?: string
  describe?: string
  email?: string
  evaluation?: string
  /** 0 面试中 / 1 已拒绝 / 2 已录取 */
  status: number
}

export const STATUS_LABEL: Record<number, string> = {
  0: '面试中',
  1: '已拒绝',
  2: '已录取',
}

export function listCandidates(page: number, limit: number) {
  return http.get<unknown, ApiResult<CandidateRow[]>>('/candidate/query_by_name/all', { params: { page, limit } })
}

export function searchCandidates(name: string, page: number, limit: number) {
  return http.get<unknown, ApiResult<CandidateRow[]>>(
    '/candidate/query_by_name/' + encodeURIComponent(name),
    { params: { page, limit } },
  )
}

export function createCandidate(dto: Partial<CandidateRow>) {
  return http.post('/candidate/create', dto)
}

export function updateCandidate(dto: Partial<CandidateRow>) {
  return http.post('/candidate/edit', dto)
}

export function deleteCandidate(candidateId: string) {
  return http.delete('/candidate/delete/' + candidateId)
}

export function acceptCandidate(id: number) {
  return http.get('/candidate/accept/' + id)
}

export function rejectCandidate(id: number) {
  return http.get('/candidate/reject/' + id)
}
