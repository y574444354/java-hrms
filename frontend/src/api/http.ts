import axios, { AxiosError } from 'axios'

/** 后端统一响应体：{ status, total?, msg?, result? }，status=2000 表示成功 */
export interface ApiResult<T> {
  status: number
  total?: number
  msg: T
  result?: string
}

export class ApiError extends Error {
  constructor(
    public code: number,
    message: string,
  ) {
    super(message)
  }
}

export const http = axios.create({
  baseURL: '/api',
  withCredentials: true,
  timeout: 15000,
})

http.interceptors.response.use(
  (response) => {
    const body = response.data as ApiResult<unknown>
    if (body && typeof body.status === 'number' && body.status !== 2000) {
      const detail = body.result ?? (typeof body.msg === 'string' ? body.msg : '请求失败')
      return Promise.reject(new ApiError(body.status, detail))
    }
    return body
  },
  (error: AxiosError) => {
    if (error.response?.status === 401) {
      // 未登录或登录过期：交给路由守卫处理
      window.dispatchEvent(new CustomEvent('hrms:unauthorized'))
      return Promise.reject(new ApiError(401, '登录已过期，请重新登录'))
    }
    return Promise.reject(new ApiError(0, error.message))
  },
)
