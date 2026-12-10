import { useQuery } from '@tanstack/react-query'
import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { getEvents } from '../api/events'
import { getNotifications } from '../api/notifications'
import { getTasks } from '../api/tasks'
import { getLastSeen, markNotificationsSeen } from '../hooks/useUnreadNotifications'
import { useUse24h } from '../hooks/useUse24h'
import { formatDateTime } from '../utils/dates'
import { getErrorMessage } from '../utils/errors'
import {
    labelFor,
    notificationChannelLabels,
    notificationStatusLabels,
    notificationTypeLabels,
} from '../utils/notificationLabels'

export default function NotificationsPage() {
  const use24h = useUse24h()
  const [seenAtOpen] = useState(getLastSeen)
  const [status, setStatus] = useState('')
  const [type, setType] = useState('')

  const notificationsQ = useQuery({
    queryKey: ['notifications'],
    queryFn: getNotifications,
    refetchInterval: 60_000,
  })
  const tasksQ = useQuery({ queryKey: ['tasks'], queryFn: () => getTasks() })
  const eventsQ = useQuery({ queryKey: ['events', 'all'], queryFn: getEvents })

  useEffect(() => {
    markNotificationsSeen()
  }, [notificationsQ.dataUpdatedAt])

  const all = notificationsQ.data ?? []
  const statuses = Array.from(new Set(all.map((n) => n.status)))
  const types = Array.from(new Set(all.map((n) => n.type)))
  const items = all.filter((n) => (!status || n.status === status) && (!type || n.type === type))

  const targetTitle = (taskId: string | null, eventId: string | null): string | null => {
    if (taskId) return tasksQ.data?.find((t) => t.id === taskId)?.title ?? 'Задача'
    if (eventId) return eventsQ.data?.find((e) => e.id === eventId)?.title ?? 'Событие'
    return null
  }

  return (
    <div className="page">
      <div className="page-header">
        <h1>Уведомления</h1>
        <Link to="/settings/notifications" className="btn btn-secondary">
          Настройки
        </Link>
      </div>

      <div className="toolbar">
        <select value={status} onChange={(e) => setStatus(e.target.value)}>
          <option value="">Все статусы</option>
          {statuses.map((s) => (
            <option key={s} value={s}>{labelFor(notificationStatusLabels, s)}</option>
          ))}
        </select>
        <select value={type} onChange={(e) => setType(e.target.value)}>
          <option value="">Все типы</option>
          {types.map((t) => (
            <option key={t} value={t}>{labelFor(notificationTypeLabels, t)}</option>
          ))}
        </select>
      </div>

      {notificationsQ.isError && <p className="form-error">{getErrorMessage(notificationsQ.error)}</p>}

      <section className="panel">
        {notificationsQ.isLoading ? (
          <p className="muted">Загрузка…</p>
        ) : items.length === 0 ? (
          <p className="muted">Уведомлений нет.</p>
        ) : (
          <ul className="notification-list">
            {items.map((n) => {
              const target = targetTitle(n.taskId, n.eventId)
              const time = n.sentAt ?? n.scheduledAt
              const isNew = n.sentAt !== null && new Date(n.sentAt).getTime() > seenAtOpen
              return (
                <li key={n.id} className={isNew ? 'notification is-new' : 'notification'}>
                  <div className="notification-main">
                    <strong>{labelFor(notificationTypeLabels, n.type)}</strong>
                    {target && <span className="muted"> · {target}</span>}
                    {n.errorMessage && <div className="form-error">{n.errorMessage}</div>}
                  </div>
                  <div className="notification-side">
                    <span className="badge">{labelFor(notificationChannelLabels, n.channel)}</span>
                    <span className="badge">{labelFor(notificationStatusLabels, n.status)}</span>
                    {time && (
                      <span className="muted">
                        {n.sentAt ? 'Отправлено' : n.status === 'PENDING' ? 'Запланировано' : 'Планировалось'}: {formatDateTime(time, use24h)}
                      </span>
                    )}
                  </div>
                </li>
              )
            })}
          </ul>
        )}
      </section>
    </div>
  )
}