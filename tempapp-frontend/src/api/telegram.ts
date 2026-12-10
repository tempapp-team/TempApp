import { api } from './client'

export interface TelegramLink {
  link: string
  expiresAt: string
}

export interface TelegramAccount {
  linked: boolean
  username: string | null
  linkedAt: string | null
}

export async function getTelegramAccount(): Promise<TelegramAccount> {
  const { data } = await api.get<TelegramAccount>('/telegram/account')
  return data
}

export async function createTelegramLink(): Promise<TelegramLink> {
  const { data } = await api.post<TelegramLink>('/telegram/link')
  return data
}

export async function unlinkTelegram(): Promise<void> {
  await api.delete('/telegram/account')
}