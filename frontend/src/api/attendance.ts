import { http, type ApiResult } from './http'

export interface PendingRow {
  attendance_id: string
  staff_id: string
  staff_name: string
  date: string
  work_days: number
  leave_days: number
  overtime_days: number
  approve: number
}

export function queryPending(leaderStaffId: string) {
  return http.get<unknown, ApiResult<PendingRow[]>>(
    '/attendance_record/approve/query/' + encodeURIComponent(leaderStaffId),
  )
}

export function approve(attendanceId: string) {
  return http.get('/attendance_record/approve_accept/' + attendanceId)
}

export function reject(attendanceId: string) {
  return http.get('/attendance_record/approve_reject/' + attendanceId)
}
