import { defineStore } from 'pinia'
import { computed, ref } from 'vue'

import { login as apiLogin, logout as apiLogout, type LoginDTO } from '../api/auth'

export interface CurrentUser {
  role: string
  staffId: string
  branchId: string
  name: string
}

const ROLE_LABEL: Record<string, string> = {
  supersys: '超级管理员',
  sys: '系统管理员',
  normal: '普通员工',
}

function decodeBase64Utf8(value: string): string {
  try {
    const binary = atob(value)
    const bytes = Uint8Array.from(binary, (c) => c.charCodeAt(0))
    return new TextDecoder().decode(bytes)
  } catch {
    return ''
  }
}

/** 从 user_cookie 解析登录态：角色_工号_分公司ID_姓名(base64) */
function readUserFromCookie(): CurrentUser | null {
  const pair = document.cookie.split('; ').find((item) => item.startsWith('user_cookie='))
  if (!pair) {
    return null
  }
  const raw = decodeURIComponent(pair.slice('user_cookie='.length))
  if (raw === 'null' || raw === '') {
    return null
  }
  const parts = raw.split('_')
  if (parts.length < 4) {
    return null
  }
  return {
    role: parts[0],
    staffId: parts[1],
    branchId: parts[2],
    name: decodeBase64Utf8(parts[3]) || parts[1],
  }
}

export const useSession = defineStore('session', () => {
  const user = ref<CurrentUser | null>(readUserFromCookie())

  const loggedIn = computed(() => user.value !== null)
  const roleLabel = computed(() => (user.value ? (ROLE_LABEL[user.value.role] ?? user.value.role) : ''))

  function refresh() {
    user.value = readUserFromCookie()
  }

  async function login(dto: LoginDTO) {
    await apiLogin(dto)
    refresh()
  }

  async function logout() {
    try {
      await apiLogout()
    } finally {
      document.cookie = 'user_cookie=; Max-Age=0; path=/'
      user.value = null
    }
  }

  return { user, loggedIn, roleLabel, login, logout, refresh }
})
