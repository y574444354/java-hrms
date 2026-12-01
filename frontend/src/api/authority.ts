import { http, type ApiResult } from './http'

export interface AuthorityRow {
  id: number
  user_type: string
  model: string
  name: string
  authority_content: string
}

export const ROLES = [
  { value: 'supersys', label: '超级管理员' },
  { value: 'sys', label: '系统管理员' },
  { value: 'normal', label: '普通员工' },
]

export const ACTIONS = [
  { value: 'create', label: '新增' },
  { value: 'query', label: '查询' },
  { value: 'update', label: '修改' },
  { value: 'delete', label: '删除' },
  { value: 'excel_add', label: 'Excel 导入' },
]

export function listByUserType(userType: string) {
  return http.get<unknown, ApiResult<AuthorityRow[]>>('/authority/query_by_user_type/' + userType)
}

export function createAuthority(dto: Partial<AuthorityRow>) {
  return http.post('/authority/create', dto)
}

export function updateAuthority(dto: { id: number; authority_content: string }) {
  return http.post('/authority/edit', dto)
}

export function setAdmin(staffId: string) {
  return http.post('/authority/set_admin/' + staffId)
}

export function setNormal(staffId: string) {
  return http.post('/authority/set_normal/' + staffId)
}
