import { http, type ApiResult } from './http'
import type { ExampleRow } from './example'

export interface ExamItem {
  num: number
  title: string
  items: string[]
  ans?: string
}

export interface ExamPaper {
  example: ExampleRow
  items: ExamItem[]
}

export interface ScoreRow {
  id: number
  example_id: string
  staff_id: string
  staff_name: string
  name: string
  date: string
  score: number
}

export function renderExam(id: number) {
  return http.get<ExamPaper>('/example/render_example/' + id)
}

export function submitExam(dto: {
  example_id: string
  staff_id: string
  staff_name: string
  name: string
  date: string
  content: string
  commit: string
}) {
  return http.post<number>('/example_score/create', dto)
}

export function listScoresByStaff(staffId: string, page: number, limit: number) {
  return http.get<ScoreRow[]>('/example_score/query_by_staff_id/' + encodeURIComponent(staffId), {
    params: { page, limit },
  })
}
