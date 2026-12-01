import { http } from './http'

export interface LoginDTO {
  staff_id: string
  user_password: string
  branch_id: string
}

export function login(dto: LoginDTO) {
  return http.post('/account/login', dto)
}

export function logout() {
  return http.post('/account/quit')
}
