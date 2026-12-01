import { computed } from 'vue'

import { useSession } from '../stores/session'

export type PermModel =
  | 'staff' | 'department' | 'rank' | 'notification' | 'attendance' | 'attendance_approve'
  | 'salary' | 'salary_record' | 'recruitment' | 'candidate' | 'example' | 'example_score'
  | 'password' | 'authority' | 'message'
export type PermAction = 'create' | 'update' | 'delete' | 'query' | 'pay' | 'import'

/**
 * 前端那份角色矩阵，只用来「藏按钮」；真正的拦截在后端（AuthorizationInterceptor + AccessGuard）。
 * 两边必须一致：改这里要同时改后端 auth/PermissionMatrix.java。
 */
const RULES: Record<string, Record<string, PermAction[]>> = {
  sys: {
    staff: ['create', 'update', 'delete', 'query', 'import'],
    notification: ['create', 'update', 'delete', 'query'],
    attendance: ['create', 'update', 'delete', 'query'],
    attendance_approve: ['update', 'query'],
    salary: ['create', 'update', 'delete', 'query'],
    salary_record: ['query', 'pay'],
    recruitment: ['create', 'update', 'delete', 'query'],
    candidate: ['create', 'update', 'delete', 'query'],
    example: ['create', 'update', 'delete', 'query'],
    example_score: ['create', 'query'],
    department: ['query'],
    rank: ['query'],
    message: ['query', 'update'],
    password: ['update'],
  },
  normal: {
    staff: ['query', 'update'],
    notification: ['query'],
    attendance: ['create', 'update', 'delete', 'query'],
    attendance_approve: ['query'],
    salary: ['query'],
    salary_record: ['query'],
    recruitment: ['query'],
    candidate: ['query'],
    example: ['query'],
    example_score: ['create', 'query'],
    department: ['query'],
    rank: ['query'],
    message: ['query', 'update'],
    password: ['update'],
  },
}

export function usePermission() {
  const session = useSession()
  const role = computed(() => session.user?.role ?? '')
  const isSuper = computed(() => role.value === 'supersys')
  const isNormal = computed(() => role.value === 'normal')

  /** 这个角色能不能做这个动作（不管数据是谁的）。 */
  function can(model: PermModel, action: PermAction): boolean {
    if (isSuper.value) return true
    return RULES[role.value]?.[model]?.includes(action) ?? false
  }

  /** 行内操作：有权限，且 normal 只能操作自己那一行。 */
  function canOnRow(model: PermModel, action: PermAction, staffId: string | undefined): boolean {
    return can(model, action) && (!isNormal.value || session.user?.staffId === staffId)
  }

  return { role, isSuper, isNormal, can, canOnRow }
}
