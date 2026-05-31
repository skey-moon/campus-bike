import axios, { type AxiosResponse } from 'axios'
import type { ApiResponse } from '@/types'
import { useAuthStore } from '@/stores/auth'

export const http = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || '',
  timeout: 20000,
  // 后端在业务/校验错误时会返回 400/403 + ApiResponse，
  // 这里让 axios 也走正常响应流程，便于统一用 unwrap 取 message。
  validateStatus: () => true
})

let authExpiredNotified = false

function notifyAuthExpired(message: string) {
  if (authExpiredNotified) return
  authExpiredNotified = true
  const auth = useAuthStore()
  auth.clear()
  if (typeof window !== 'undefined') {
    window.alert(message)
    if (!window.location.pathname.startsWith('/login')) {
      window.location.href = '/login'
    }
  }
}

http.interceptors.request.use((config) => {
  const auth = useAuthStore()
  auth.hydrate()
  if (auth.token) {
    config.headers = config.headers || {}
    config.headers.Authorization = `Bearer ${auth.token}`
  }
  return config
})

http.interceptors.response.use((response) => {
  const status = response?.status
  const payload: any = response?.data
  const message = typeof payload?.message === 'string' ? payload.message : ''

  if (status === 401 || status === 403) {
    notifyAuthExpired(message || '登录已失效，请重新登录')
  } else if (payload && payload.code === -1 && message.includes('未登录')) {
    notifyAuthExpired('登录已失效，请重新登录')
  }

  return response
})

export async function unwrap<T>(p: Promise<{ data: ApiResponse<T> }>): Promise<T> {
  const res = (await p) as AxiosResponse<ApiResponse<T>>
  const payload: any = res?.data

  if (!payload || typeof payload !== 'object' || typeof payload.code !== 'number') {
    const status = typeof res?.status === 'number' ? res.status : 0
    if (typeof payload === 'string' && payload.trim()) {
      const snippet = payload.trim().slice(0, 200)
      throw new Error(`请求失败(${status}): ${snippet}`)
    }
    const hint = status ? `请求失败(${status})` : '请求失败'
    throw new Error(hint)
  }
  if (payload.code !== 0) throw new Error(payload.message || '请求失败')
  return payload.data as T
}
