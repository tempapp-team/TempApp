import { useQuery } from '@tanstack/react-query'
import { useState } from 'react'
import { Link } from 'react-router-dom'
import { getEventsBetween } from '../api/events'
import { getDailyStats } from '../api/pomodoro'
import { getTasks } from '../api/tasks'
import { useAuth } from '../hooks/useAuth'
import { useUse24h } from '../hooks/useUse24h'
import type { Task } from '../types'
import { addDays, formatDateTime, formatDuration, isSameLocalDay, toLocalDateString } from '../utils/dates'
import { getErrorMessage } from '../utils/errors'
import { taskPriorityLabels } from '../utils/labels'

const isActive = (t: Task) => t.status === 'NEW' || t.status === 'IN_PROGRESS'

function greeting(hour: number): string {
  if (hour < 6) return 'Доброй ночи'
  if (hour < 12) return 'Доброе утро'
  if (hour < 18) return 'Добрый день'
  return 'Добрый вечер'
}

export default function HomePage() {
  const { user } = useAuth()
  const use24h = useUse24h()
  const [now] = useState(() => new Date())
  const todayStr = toLocalDateString(now)

  const tasksQ = useQuery({ queryKey: ['tasks'], queryFn: () => getTasks() })
  const eventsQ = useQuery({
    queryKey: ['events', 'upcoming', todayStr],
    queryFn: () => getEventsBetween(now.toISOString(), addDays(now, 7).toISOString()),
  })
  const utcDateStr = now.toISOString().slice(0, 10)
  const pomodoroQ = useQuery({
    queryKey: ['pomodoro', 'daily', utcDateStr],
    queryFn: () => getDailyStats(utcDateStr),
  })

  const tasks = tasksQ.data ?? []
  const dueToday = tasks.filter(
    (t) => isActive(t) && t.dueAt && isSameLocalDay(new Date(t.dueAt), now),
  )
  const completedToday = tasks.filter(
    (t) => t.completedAt && isSameLocalDay(new Date(t.completedAt), now),
  )
  const overdue = tasks.filter((t) => isActive(t) && t.dueAt && new Date(t.dueAt) < now)
  const upcomingDeadlines = tasks
    .filter((t) => isActive(t) && t.dueAt && new Date(t.dueAt) >= now)
    .sort((a, b) => new Date(a.dueAt!).getTime() - new Date(b.dueAt!).getTime())
    .slice(0, 5)
  const events = (eventsQ.data ?? []).slice(0, 5)

  return (
    <div className="page">
      <div className="page-header">
        <h1>
          {greeting(now.getHours())}, {user?.displayName}!
        </h1>
        <Link to="/tasks?new=1" className="btn">
          + Новая задача
        </Link>
      </div>

      {tasksQ.isError && <p className="form-error">{getErrorMessage(tasksQ.error)}</p>}

      <section className="stat-grid">
        <div className="stat-card">
          <span className="stat-value">{tasksQ.isLoading ? '…' : dueToday.length}</span>
          <span className="stat-label">Задач на сегодня</span>
        </div>
        <div className="stat-card">
          <span className="stat-value">{tasksQ.isLoading ? '…' : completedToday.length}</span>
          <span className="stat-label">Выполнено сегодня</span>
        </div>
        <div className="stat-card">
          <span className="stat-value">{tasksQ.isLoading ? '…' : overdue.length}</span>
          <span className="stat-label">Просрочено</span>
        </div>
        <div className="stat-card">
          <span className="stat-value">
            {pomodoroQ.isLoading ? '…' : formatDuration(pomodoroQ.data?.totalWorkSeconds ?? 0)}
          </span>
          <span className="stat-label">
            Pomodoro сегодня ({pomodoroQ.data?.completedSessions ?? 0} сессий)
          </span>
        </div>
      </section>

      <div className="two-col">
        <section className="panel">
          <h2>Ближайшие дедлайны</h2>
          {tasksQ.isLoading ? (
            <p className="muted">Загрузка…</p>
          ) : upcomingDeadlines.length === 0 ? (
            <p className="muted">Ближайших дедлайнов нет.</p>
          ) : (
            <ul className="list">
              {upcomingDeadlines.map((t) => (
                <li key={t.id}>
                  <div>
                    <strong>{t.title}</strong>
                    <span className="muted"> · {taskPriorityLabels[t.priority]}</span>
                  </div>
                  <span className="muted">{formatDateTime(t.dueAt!, use24h)}</span>
                </li>
              ))}
            </ul>
          )}
        </section>

        <section className="panel">
          <h2>События на 7 дней</h2>
          {eventsQ.isError && <p className="form-error">{getErrorMessage(eventsQ.error)}</p>}
          {eventsQ.isLoading ? (
            <p className="muted">Загрузка…</p>
          ) : events.length === 0 ? (
            <p className="muted">Ближайших событий нет.</p>
          ) : (
            <ul className="list">
              {events.map((e) => (
                <li key={e.id}>
                  <div>
                    <strong>{e.title}</strong>
                    {e.location && <span className="muted"> · {e.location}</span>}
                  </div>
                  <span className="muted">{formatDateTime(e.startAt, use24h)}</span>
                </li>
              ))}
            </ul>
          )}
        </section>
      </div>
    </div>
  )
}