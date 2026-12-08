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

let refreshPromise: Promise<unknown> | null = null

http.interceptors.response.use(
  (response) => response,
  async (error) => {
    const config = error.config as (AxiosRequestConfig & { __retried?: boolean }) | undefined
    const status = error.response?.status
    const url = config?.url ?? ''
    if (status === 401 && config && !config.__retried && !url.includes('/auth/refresh') && !url.includes('/auth/login')) {
      config.__retried = true
      if (!refreshPromise) {
        refreshPromise = http.post('/auth/refresh').finally(() => {
          refreshPromise = null
        })
      }
      try {
        await refreshPromise
        return http.request(config)
      } catch {
        return Promise.reject(error)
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
