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


export interface AttendanceRow {
  id?: number
  attendance_id: string
  staff_id: string
  staff_name: string
  date: string
  work_days: number
  leave_days: number
  overtime_days: number
  approve: number
}

export function listAttendance(page: number, limit: number) {
  return http.get<unknown, ApiResult<AttendanceRow[]>>('/attendance_record/query/all', { params: { page, limit } })
}

export function listAttendanceByName(name: string, page: number, limit: number) {
  return http.get<unknown, ApiResult<AttendanceRow[]>>(
    '/attendance_record/query_history_by_name/' + encodeURIComponent(name),
    { params: { page, limit } },
  )
}

export function createAttendance(dto: Partial<AttendanceRow>) {
  return http.post('/attendance_record/create', dto)
}

export function updateAttendance(dto: Partial<AttendanceRow>) {
  return http.post('/attendance_record/edit', dto)
}

export function deleteAttendance(attendanceId: string) {
  return http.delete('/attendance_record/delete/' + attendanceId)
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
