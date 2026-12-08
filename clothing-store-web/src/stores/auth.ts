import { defineStore } from 'pinia'
import { ref } from 'vue'
import { request } from '@/api/http'
import type { User } from '@/api/auth'

export const useAuthStore = defineStore('auth', () => {
  const user = ref<User | null>(null)
  const loaded = ref(false)

  async function fetchMe() {
    try {
      user.value = await request<User>({ url: '/auth/me', method: 'get' })
    } catch {
      user.value = null
    } finally {
      loaded.value = true
    }
  }

  function setUser(next: User | null) {
    user.value = next
    loaded.value = true
  }

  async function logout() {
    try {
      await request<void>({ url: '/auth/logout', method: 'post' })
    } finally {
      user.value = null
    }
  }

  return { user, loaded, fetchMe, setUser, logout }
})
