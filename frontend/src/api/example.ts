import { http } from './http'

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
  return http.get<ExampleRow[]>('/example/query/all', { params: { page, limit } })
}

export function searchExamples(name: string, page: number, limit: number) {
  return http.get<ExampleRow[]>('/example/query/' + encodeURIComponent(name), {
    params: { page, limit },
  })
}

export function createExample(dto: Partial<ExampleRow>) {
  return http.post('/example/create', dto)
}

export function updateExample(dto: Partial<ExampleRow>) {
  return http.post('/example/edit', dto)
}

export interface ParsedItem {
  num: number
  title: string
  items: string[]
  ans: string
}

/** 上传 xlsx 题库，返回解析后的题目（go 版返回字符串，这里直接给数组）。 */
export function parseExampleFile(file: File) {
  const data = new FormData()
  data.append('example_excel', file)
  return http.post<ParsedItem[]>('/example/parse_example_content', data)
}

export function deleteExample(exampleId: string) {
  return http.delete('/example/delete/' + exampleId)
}
