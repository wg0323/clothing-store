import { defineStore } from 'pinia'
import { ref } from 'vue'
import { ensureSession, request, setAccessToken } from '@/api/http'
import type { User } from '@/api/auth'

export const useAuthStore = defineStore('auth', () => {
  const user = ref<User | null>(null)
  const loaded = ref(false)

  /** 启动时用 refresh Cookie 换 access token，再取当前用户 */
  async function bootstrap() {
    try {
      if (await ensureSession()) {
        user.value = await request<User>({ url: '/auth/me', method: 'get' })
      }
    } catch {
      user.value = null
    } finally {
      loaded.value = true
    }
  }

  function setSession(next: User, token: string) {
    setAccessToken(token)
    user.value = next
    loaded.value = true
  }

  async function logout() {
    try {
      await request<void>({ url: '/web/auth/logout', method: 'post' })
    } catch {
      // 会话已失效时也要清掉本地状态
    } finally {
      setAccessToken(null)
      user.value = null
    }
  }

  return { user, loaded, bootstrap, setSession, logout }
})
