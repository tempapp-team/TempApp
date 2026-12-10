import { useQuery } from '@tanstack/react-query'
import { useState } from 'react'
import { getTaskStats, getWeeklyStats } from '../api/pomodoro'
import { BarChart } from '../components/BarChart'
import { formatDuration } from '../utils/dates'
import { getErrorMessage } from '../utils/errors'
import { addDaysIso, formatIsoDate, startOfWeekIso, utcToday } from '../utils/isoDates'

type Period = 'week' | '30' | '90' | '365'

const periodLabels: Record<Period, string> = {
  week: 'Выбранная неделя',
  '30': 'Последние 30 дней',
  '90': 'Последние 90 дней',
  '365': 'Последний год',
}

export default function StatisticsPage() {
  const today = utcToday()
  const [weekStart, setWeekStart] = useState(() => startOfWeekIso(today))
  const [period, setPeriod] = useState<Period>('week')

  const weekEnd = addDaysIso(weekStart, 6)
  const canGoNext = addDaysIso(weekStart, 7) <= today

  const range =
    period === 'week'
      ? { start: weekStart, end: weekEnd > today ? today : weekEnd }
      : { start: addDaysIso(today, -(Number(period) - 1)), end: today }

  const weeklyQ = useQuery({
    queryKey: ['pomodoro', 'weekly', weekStart],
    queryFn: () => getWeeklyStats(weekStart),
  })
  const tasksQ = useQuery({
    queryKey: ['pomodoro', 'by-task', range.start, range.end],
    queryFn: () => getTaskStats(range.start, range.end),
  })

  const week = weeklyQ.data
  const days = week?.dailyStatistics ?? []
  const elapsedDays = days.filter((d) => d.date <= today).length
  const avgWork = week && elapsedDays > 0 ? week.totalWorkSeconds / elapsedDays : 0

  const taskStats = tasksQ.data ?? []
  const maxTask = Math.max(...taskStats.map((t) => t.totalWorkSeconds), 1)

  const weekTitle = `${formatIsoDate(weekStart, { day: 'numeric', month: 'short' })} – ${formatIsoDate(weekEnd, {
    day: 'numeric',
    month: 'short',
    year: 'numeric',
  })}`

  return (
    <div className="page">
      <div className="page-header">
        <h1>Статистика Pomodoro</h1>
      </div>

      <div className="calendar-toolbar">
        <div className="calendar-nav">
          <button className="btn btn-secondary" onClick={() => setWeekStart(addDaysIso(weekStart, -7))}>
            ‹
          </button>
          <button className="btn btn-secondary" onClick={() => setWeekStart(startOfWeekIso(today))}>
            Эта неделя
          </button>
          <button
            className="btn btn-secondary"
            disabled={!canGoNext}
            onClick={() => setWeekStart(addDaysIso(weekStart, 7))}
          >
            ›
          </button>
        </div>
        <strong>{weekTitle}</strong>
      </div>

      {weeklyQ.isError && <p className="form-error">{getErrorMessage(weeklyQ.error)}</p>}

      <section className="stat-grid">
        <div className="stat-card">
          <span className="stat-value">{week ? week.completedSessions : '…'}</span>
          <span className="stat-label">Завершённых сессий</span>
        </div>
        <div className="stat-card">
          <span className="stat-value">{week ? formatDuration(week.totalWorkSeconds) : '…'}</span>
          <span className="stat-label">Время работы</span>
        </div>
        <div className="stat-card">
          <span className="stat-value">{week ? formatDuration(week.totalBreakSeconds) : '…'}</span>
          <span className="stat-label">Время перерывов</span>
        </div>
        <div className="stat-card">
          <span className="stat-value">{week ? formatDuration(avgWork) : '…'}</span>
          <span className="stat-label">В среднем за день</span>
        </div>
      </section>

      <section className="panel">
        <h2>Работа по дням</h2>
        {weeklyQ.isLoading ? (
          <p className="muted">Загрузка…</p>
        ) : (
          <BarChart
            bars={days.map((d) => ({
              key: d.date,
              label: formatIsoDate(d.date, { weekday: 'short', day: 'numeric' }),
              value: d.totalWorkSeconds,
              display: d.totalWorkSeconds > 0 ? formatDuration(d.totalWorkSeconds) : '',
              dimmed: d.date > today,
            }))}
          />
        )}
      </section>

      <section className="panel">
        <div className="page-header">
          <h2>По задачам</h2>
          <select value={period} onChange={(e) => setPeriod(e.target.value as Period)}>
            {(Object.keys(periodLabels) as Period[]).map((p) => (
              <option key={p} value={p}>{periodLabels[p]}</option>
            ))}
          </select>
        </div>

        {tasksQ.isError && <p className="form-error">{getErrorMessage(tasksQ.error)}</p>}

        {tasksQ.isLoading ? (
          <p className="muted">Загрузка…</p>
        ) : taskStats.length === 0 ? (
          <p className="muted">За этот период нет завершённых сессий, привязанных к задачам.</p>
        ) : (
          <ul className="task-stats">
            {taskStats.map((t) => (
              <li key={t.taskId}>
                <div className="task-stats-head">
                  <strong>{t.taskTitle}</strong>
                  <span className="muted">
                    {t.completedSessions} сесс. · {formatDuration(t.totalWorkSeconds)}
                  </span>
                </div>
                <div className="progress">
                  <div className="progress-bar" style={{ width: `${(t.totalWorkSeconds / maxTask) * 100}%` }} />
                </div>
              </li>
            ))}
          </ul>
        )}
      </section>

      <p className="muted">
        Учитываются только завершённые сессии (включая завершённые досрочно). Границы дней определяются по UTC, поэтому
        сессии между 00:00 и 03:00 по Москве попадают в предыдущий день.
      </p>
    </div>
  )
}