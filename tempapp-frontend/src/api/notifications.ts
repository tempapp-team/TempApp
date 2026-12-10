import { api } from './client'

export interface AppNotification {
  id: string
  taskId: string | null
  eventId: string | null
  type: string
  channel: string
  status: string
  scheduledAt: string | null
  sentAt: string | null
  errorMessage: string | null
  createdAt: string
}

export interface NotificationSettings {
  notifyNewTasks: boolean
  notifyDeadlines: boolean
  notifyCompletedTasks: boolean
  notifyRescheduledTasks: boolean
  notifyEvents: boolean
  notifyRest: boolean
  deadline24h: boolean
  deadline1h: boolean
  deadline15m: boolean
  quietHoursStart: string | null
  quietHoursEnd: string | null
  maxNotificationsPerDay: number | null
  use24HourFormat: boolean
}

export async function getNotifications(): Promise<AppNotification[]> {
  const { data } = await api.get<AppNotification[]>('/notifications')
  return data
}

export async function getNotificationSettings(): Promise<NotificationSettings> {
  const { data } = await api.get<NotificationSettings>('/notifications/settings')
  return data
}

export async function updateNotificationSettings(
  payload: NotificationSettings,
): Promise<NotificationSettings> {
  const { data } = await api.put<NotificationSettings>('/notifications/settings', payload)
  return data
}