import { http } from './http'

export interface MessageRow {
  id: number
  staff_id: string
  title: string
  content: string
  type: string
  /** 0 未读 / 1 已读 */
  is_read: number
  created_at: string
}

export function listMessages(staffId: string, unreadOnly: boolean, page: number, limit: number) {
  return http.get<MessageRow[]>('/message/query/' + encodeURIComponent(staffId), {
    params: { unreadOnly, page, limit },
  })
}

export function unreadCount(staffId: string) {
  return http.get<number>('/message/unread_count/' + encodeURIComponent(staffId))
}

export function markRead(id: number) {
  return http.post('/message/read/' + id)
}

export function markAllRead(staffId: string) {
  return http.post('/message/read_all/' + encodeURIComponent(staffId))
}
