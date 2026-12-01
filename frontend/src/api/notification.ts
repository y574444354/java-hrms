import { http, type ApiResult } from './http'

export interface NotificationRow {
  id?: number
  notice_id: string
  notice_title: string
  notice_content: string
  type: string
  date: string
}

/** 通知类型，与 go 版表单下拉一致 */
export const NOTICE_TYPES = ['新闻通知', '培训通知', '公司通知', '紧急通知']

export function listNotifications(page: number, limit: number) {
  return http.get<unknown, ApiResult<NotificationRow[]>>('/notification/query/all', { params: { page, limit } })
}

export function searchNotifications(title: string, page: number, limit: number) {
  return http.get<unknown, ApiResult<NotificationRow[]>>(
    '/notification/query/' + encodeURIComponent(title),
    { params: { page, limit } },
  )
}

export function createNotification(dto: Partial<NotificationRow>) {
  return http.post('/notification/create', dto)
}

export function updateNotification(dto: Partial<NotificationRow>) {
  return http.post('/notification/edit', dto)
}

export function deleteNotification(noticeId: string) {
  return http.delete('/notification/delete/' + noticeId)
}
