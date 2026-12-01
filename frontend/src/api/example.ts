import { http, type ApiResult } from './http'

export interface ExampleRow {
  id?: number
  example_id: string
  name: string
  describe?: string
  date?: string
  limit?: number
  content?: string
}

export function listExamples(page: number, limit: number) {
  return http.get<unknown, ApiResult<ExampleRow[]>>('/example/query/all', { params: { page, limit } })
}

export function searchExamples(name: string, page: number, limit: number) {
  return http.get<unknown, ApiResult<ExampleRow[]>>('/example/query/' + encodeURIComponent(name), {
    params: { page, limit },
  })
}

export function createExample(dto: Partial<ExampleRow>) {
  return http.post('/example/create', dto)
}

export function updateExample(dto: Partial<ExampleRow>) {
  return http.post('/example/edit', dto)
}

export function deleteExample(exampleId: string) {
  return http.delete('/example/delete/' + exampleId)
}
