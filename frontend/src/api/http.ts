import axios, { AxiosError, type AxiosRequestConfig } from 'axios'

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

const instance = axios.create({
  baseURL: '/api',
  withCredentials: true,
  timeout: 15000,
})

/**
 * 统一出口：把 {status:2000} 之外的结果转成 ApiError，401 交给路由守卫。
 *
 * 类型是诚实的：调用方拿到的是 ApiResult<T>，不是 AxiosResponse。
 */
async function request<T>(config: AxiosRequestConfig): Promise<ApiResult<T>> {
  try {
    const response = await instance.request<ApiResult<T>>(config)
    const body = response.data
    if (body && typeof body.status === 'number' && body.status !== 2000) {
      const detail = body.result ?? (typeof body.msg === 'string' ? body.msg : '请求失败')
      throw new ApiError(body.status, detail)
    }
    return body
  } catch (e) {
    if (e instanceof ApiError) {
      throw e
    }
    const err = e as AxiosError
    if (err.response?.status === 401) {
      window.dispatchEvent(new CustomEvent('hrms:unauthorized'))
      throw new ApiError(401, '登录已过期，请重新登录')
    }
    // 403 = 有登录态但没权限，后端在 message 里说清是哪个动作
    if (err.response?.status === 403) {
      const body = err.response.data as { message?: string } | undefined
      throw new ApiError(403, body?.message ?? '没有权限')
    }
    throw new ApiError(0, err.message)
  }
}

/**
 * go 版把空列表返回成 2001，不是错误。列表接口统一归一成空数组。
 *
 * 约定留在边界，页面拿到的永远是数组。
 */
export async function listOrEmpty<T>(request: Promise<ApiResult<T[]>>): Promise<ApiResult<T[]>> {
  try {
    return await request
  } catch (e) {
    if (e instanceof ApiError && e.code === 2001) {
      return { status: 2001, total: 0, msg: [] }
    }
    throw e
  }
}

export const http = {
  get: <T>(url: string, config?: AxiosRequestConfig) => request<T>({ ...config, url, method: 'GET' }),
  post: <T = void>(url: string, data?: unknown, config?: AxiosRequestConfig) =>
    request<T>({ ...config, url, method: 'POST', data }),
  delete: <T = void>(url: string, config?: AxiosRequestConfig) =>
    request<T>({ ...config, url, method: 'DELETE' }),
}
