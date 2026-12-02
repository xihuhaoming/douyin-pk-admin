import { computed, ref } from 'vue'
import { defineStore } from 'pinia'
import type { LoginPayload, LoginResult, UserInfo } from '@/types/auth'

const TOKEN_KEY = 'peisong_admin_token'
const USER_KEY = 'peisong_admin_user'

function readUser(): UserInfo | null {
  try {
    const raw = localStorage.getItem(USER_KEY)
    return raw ? (JSON.parse(raw) as UserInfo) : null
  } catch {
    return null
  }
}

export const useAuthStore = defineStore('auth', () => {
  const token = ref(localStorage.getItem(TOKEN_KEY) || '')
  const user = ref<UserInfo | null>(readUser())

  const isLoggedIn = computed(() => Boolean(token.value))
  const permissions = computed(() => user.value?.permissions ?? [])

  async function login(payload: LoginPayload) {
    // 演示账号：admin / 123456
    await new Promise((resolve) => setTimeout(resolve, 500))

    if (payload.username !== 'admin' || payload.password !== '123456') {
      throw new Error('用户名或密码错误')
    }

    const result: LoginResult = {
      token: `mock-admin-token-${Date.now()}`,
      user: {
        id: 1,
        username: 'admin',
        displayName: '平台管理员',
        role: '超级管理员',
        merchantName: '平台运营中心',
        permissions: ['*'],
      },
    }

    token.value = result.token
    user.value = result.user
    localStorage.setItem(TOKEN_KEY, result.token)
    localStorage.setItem(USER_KEY, JSON.stringify(result.user))
  }

  function logout() {
    token.value = ''
    user.value = null
    localStorage.removeItem(TOKEN_KEY)
    localStorage.removeItem(USER_KEY)
  }

  function hasPermission(permission?: string) {
    if (!permission) return true
    return (
      permissions.value.includes('*') || permissions.value.includes(permission)
    )
  }

  return {
    token,
    user,
    isLoggedIn,
    permissions,
    login,
    logout,
    hasPermission,
  }
})
