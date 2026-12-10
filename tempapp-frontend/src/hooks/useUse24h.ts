import { useQuery } from '@tanstack/react-query'
import { getNotificationSettings } from '../api/notifications'

export function useUse24h(): boolean {
  const settingsQ = useQuery({
    queryKey: ['notification-settings'],
    queryFn: getNotificationSettings,
    staleTime: 5 * 60_000,
  })
  return settingsQ.data?.use24HourFormat ?? true
}