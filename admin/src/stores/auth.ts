import { computed, ref } from 'vue'
import { defineStore } from 'pinia'
import { api } from '@/api'

const TOKEN_KEY = 'pk_admin_token'

export const useAuthStore = defineStore('auth', () => {
  const token = ref(localStorage.getItem(TOKEN_KEY) || '')
  const displayName = ref('运营管理员')
  const isLoggedIn = computed(() => Boolean(token.value))

  async function login(value: string) {
    const result = await api.login(value.trim())
    token.value = result.token
    displayName.value = result.displayName || '运营管理员'
    localStorage.setItem(TOKEN_KEY, token.value)
  }

  function logout() {
    token.value = ''
    localStorage.removeItem(TOKEN_KEY)
  }

  function hasPermission() {
    return true
  }

  return { token, displayName, isLoggedIn, login, logout, hasPermission }
})
