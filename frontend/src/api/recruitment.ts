import { http, type ApiResult } from './http'

export interface RecruitmentRow {
  id?: number
  recruitment_id: string
  job_name: string
  job_type: string
  base_location: string
  base_salary: string
  edu_level: string
  experience: string
  describe?: string
  email: string
}

export function listRecruitments(page: number, limit: number) {
  return http.get<unknown, ApiResult<RecruitmentRow[]>>('/recruitment/query/all', { params: { page, limit } })
}

export function searchRecruitments(jobName: string, page: number, limit: number) {
  return http.get<unknown, ApiResult<RecruitmentRow[]>>(
    '/recruitment/query/' + encodeURIComponent(jobName),
    { params: { page, limit } },
  )
}

export function createRecruitment(dto: Partial<RecruitmentRow>) {
  return http.post('/recruitment/create', dto)
}

export function updateRecruitment(dto: Partial<RecruitmentRow>) {
  return http.post('/recruitment/edit', dto)
}

export function deleteRecruitment(recruitmentId: string) {
  return http.delete('/recruitment/delete/' + recruitmentId)
}
