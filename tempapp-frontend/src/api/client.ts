import axios, { type AxiosError, type InternalAxiosRequestConfig } from 'axios'
import type { LoginResponse } from '../types'
import { tokenStorage } from './tokenStorage'

export const AUTH_EXPIRED_EVENT = 'tempapp:auth-expired'

export const api = axios.create({
  baseURL: '/api',
  headers: { 'Content-Type': 'application/json' },
})

// Клиент без перехватчиков: только для запроса обновления токена
const bare = axios.create({ baseURL: '/api' })

api.interceptors.request.use((config) => {
  const token = tokenStorage.getAccess()
  if (token) config.headers.Authorization = `Bearer ${token}`
  return config
})

let refreshPromise: Promise<string> | null = null

async function refreshTokens(): Promise<string> {
  const refreshToken = tokenStorage.getRefresh()
  if (!refreshToken) throw new Error('Нет refresh-токена')
  const { data } = await bare.post<LoginResponse>('/auth/refresh', { refreshToken })
  tokenStorage.set(data)
  return data.accessToken
}

type RetriableConfig = InternalAxiosRequestConfig & { _retry?: boolean }

api.interceptors.response.use(
  (response) => response,
  async (error: AxiosError) => {
    const original = error.config as RetriableConfig | undefined
    const url = original?.url ?? ''
    const isAuthCall = url.startsWith('/auth/') || url === '/users/register'

    if (error.response?.status === 401 && original && !original._retry && !isAuthCall) {
      original._retry = true
      try {
        // Параллельные запросы ждут одно общее обновление
        refreshPromise ??= refreshTokens().finally(() => {
          refreshPromise = null
        })
        const token = await refreshPromise
        original.headers.Authorization = `Bearer ${token}`
        return api(original)
      } catch {
        tokenStorage.clear()
        window.dispatchEvent(new Event(AUTH_EXPIRED_EVENT))
      }
    }
    return Promise.reject(error)
  },
)