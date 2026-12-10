import type { LoginRequest, LoginResponse, RegisterRequest, User } from '../types'
import { api } from './client'

export async function loginRequest(payload: LoginRequest): Promise<LoginResponse> {
  const { data } = await api.post<LoginResponse>('/auth/login', payload)
  return data
}

export async function registerRequest(payload: RegisterRequest): Promise<User> {
  const { data } = await api.post<User>('/users/register', payload)
  return data
}

export async function logoutRequest(refreshToken: string): Promise<void> {
  await api.post('/auth/logout', { refreshToken })
}

export async function fetchMe(): Promise<User> {
  const { data } = await api.get<User>('/users/me')
  return data
}