import { useQuery } from '@tanstack/react-query'
import { useEffect, useState } from 'react'
import { getNotifications } from '../api/notifications'

const KEY = 'tempapp.notificationsSeenAt'
const EVENT = 'tempapp:notifications-seen'

export function getLastSeen(): number {
  const raw = localStorage.getItem(KEY)
  if (raw) return Number(raw)
  const now = Date.now()
  localStorage.setItem(KEY, String(now))
  return now
}

export function markNotificationsSeen(): void {
  localStorage.setItem(KEY, String(Date.now()))
  window.dispatchEvent(new Event(EVENT))
}

export function useUnreadCount(): number {
  const [lastSeen, setLastSeen] = useState(getLastSeen)

  useEffect(() => {
    const handler = () => setLastSeen(getLastSeen())
    window.addEventListener(EVENT, handler)
    return () => window.removeEventListener(EVENT, handler)
  }, [])

  const notificationsQ = useQuery({
    queryKey: ['notifications'],
    queryFn: getNotifications,
    refetchInterval: 60_000,
  })

  return (notificationsQ.data ?? []).filter(
    (n) => n.sentAt && new Date(n.sentAt).getTime() > lastSeen,
  ).length
}