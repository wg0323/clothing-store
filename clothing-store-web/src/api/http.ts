import axios, { type AxiosRequestConfig } from 'axios'

export interface ApiResult<T> {
  code: number
  message: string
  data: T
}

const http = axios.create({
  baseURL: '/api',
  timeout: 10000,
  withCredentials: true
})

/** access token 只放内存，刷新页面后靠 HttpOnly refresh Cookie 重新换取 */
let accessToken: string | null = null
let refreshPromise: Promise<string | null> | null = null

export function setAccessToken(token: string | null) {
  accessToken = token
}

http.interceptors.request.use((config) => {
  if (accessToken) {
    config.headers.set('Authorization', `Bearer ${accessToken}`)
  }
  return config
})

function refreshSession(): Promise<string | null> {
  if (!refreshPromise) {
    refreshPromise = http
      .post<ApiResult<{ accessToken: string }>>('/web/auth/refresh')
      .then((response) => {
        accessToken = response.data.data.accessToken
        return accessToken
      })
      .catch(() => {
        accessToken = null
        return null
      })
      .finally(() => {
        refreshPromise = null
      })
  }
  return refreshPromise
}

export async function ensureSession(): Promise<boolean> {
  if (accessToken) {
    return true
  }
  return (await refreshSession()) !== null
}

http.interceptors.response.use(
  (response) => response,
  async (error) => {
    const config = error.config as (AxiosRequestConfig & { __retried?: boolean }) | undefined
    const status = error.response?.status
    const url = config?.url ?? ''
    if (status === 401 && config && !config.__retried && !url.includes('/auth/refresh') && !url.includes('/auth/login')) {
      config.__retried = true
      if (await refreshSession()) {
        return http.request(config)
      }
    }
    return Promise.reject(error)
  }
)

export async function request<T>(config: AxiosRequestConfig): Promise<T> {
  const response = await http.request<ApiResult<T>>(config)
  if (response.data.code !== 0) {
    throw new Error(response.data.message)
  }
  return response.data.data
}
