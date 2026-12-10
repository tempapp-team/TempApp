import { useQuery, useQueryClient } from '@tanstack/react-query'
import { useEffect, useRef, useState } from 'react'
import {
    cancelSession,
    completeSession,
    createSession,
    getSessions,
    pauseSession,
    resumeSession,
    updateSession,
    type PomodoroSession,
    type PomodoroStatus,
} from '../api/pomodoro'
import { getTasks } from '../api/tasks'
import { PomodoroSettingsForm } from '../components/PomodoroSettingsForm'
import { useNow } from '../hooks/useNow'
import { formatDuration, isSameLocalDay } from '../utils/dates'
import { getErrorMessage } from '../utils/errors'
import { computeProgress, formatClock } from '../utils/pomodoro'
import { loadSettings, saveSettings } from '../utils/pomodoroSettings'
import { beep } from '../utils/sound'

const statusLabels: Record<PomodoroStatus, string> = {
  RUNNING: 'Идёт',
  PAUSED: 'Пауза',
  COMPLETED: 'Завершена',
  CANCELLED: 'Отменена',
}

export default function PomodoroPage() {
  const queryClient = useQueryClient()
  const now = useNow()
  const [settings, setSettings] = useState(loadSettings)
  const [showSettings, setShowSettings] = useState(false)
  const [taskId, setTaskId] = useState('')
  const [busy, setBusy] = useState(false)
  const [error, setError] = useState<string | null>(null)

  const sessionsQ = useQuery({ queryKey: ['pomodoro', 'sessions'], queryFn: getSessions })
  const tasksQ = useQuery({ queryKey: ['tasks'], queryFn: () => getTasks() })

  const sessions = sessionsQ.data ?? []
  const tasks = tasksQ.data ?? []
  const active = sessions.find((s) => s.status === 'RUNNING' || s.status === 'PAUSED')
  const progress = active ? computeProgress(active, now) : null

  const today = new Date()
  const startedToday = sessions
    .filter((s) => isSameLocalDay(new Date(s.startedAt), today))
    .sort((a, b) => new Date(b.startedAt).getTime() - new Date(a.startedAt).getTime())
  const completedToday = startedToday.filter((s) => s.status === 'COMPLETED')
  const workToday = completedToday.reduce((sum, s) => sum + (s.actualWorkSeconds ?? 0), 0)

  const nextBreakIsLong =
    settings.longBreakEvery > 0 && (completedToday.length + 1) % settings.longBreakEvery === 0
  const nextBreakMinutes = nextBreakIsLong ? settings.longBreakMinutes : settings.breakMinutes

  const taskTitle = (id: string | null) => tasks.find((t) => t.id === id)?.title ?? null

  const run = async (action: () => Promise<unknown>) => {
    setBusy(true)
    setError(null)
    try {
      await action()
    } catch (e) {
      setError(getErrorMessage(e))
    } finally {
      await queryClient.invalidateQueries({ queryKey: ['pomodoro'] })
      setBusy(false)
    }
  }

  const saveActuals = (session: PomodoroSession, atMs: number) => {
    const p = computeProgress(session, atMs)
    return updateSession(session.id, {
      actualWorkSeconds: Math.floor(p.workElapsed),
      actualBreakSeconds: Math.floor(p.breakElapsed),
    })
  }

  const start = () =>
    run(() =>
      createSession({
        taskId: taskId || null,
        plannedWorkSeconds: settings.workMinutes * 60,
        plannedBreakSeconds: nextBreakMinutes * 60,
      }),
    )

  const pause = () => {
    if (!active) return
    return run(async () => {
      const paused = await pauseSession(active.id)
      const at = paused.pausedAt ? new Date(paused.pausedAt).getTime() : Date.now()
      await saveActuals(active, at)
    })
  }

  const resume = () => {
    if (!active) return
    return run(() => resumeSession(active.id))
  }

  const finish = () => {
    if (!active) return
    return run(async () => {
      await saveActuals(active, Date.now())
      await completeSession(active.id)
    })
  }

  const cancel = () => {
    if (!active) return
    if (!window.confirm('Отменить сессию? Она не попадёт в статистику.')) return
    return run(() => cancelSession(active.id))
  }

  // Автозавершение, когда закончился перерыв
  const autoFinished = useRef<string | null>(null)
  const phase = progress?.phase ?? null
  useEffect(() => {
    if (active && active.status === 'RUNNING' && phase === 'done' && autoFinished.current !== active.id) {
      autoFinished.current = active.id
      void finish()
    }
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [active?.id, active?.status, phase])

  // Звук при смене фазы
  const prevPhase = useRef(phase)
  useEffect(() => {
    const prev = prevPhase.current
    prevPhase.current = phase
    if ((prev === 'work' && (phase === 'break' || phase === 'done')) || (prev === 'break' && phase === 'done')) {
      beep()
    }
  }, [phase])

  const planWork = active?.plannedWorkSeconds ?? settings.workMinutes * 60
  const planBreak = active?.plannedBreakSeconds ?? nextBreakMinutes * 60
  const remaining =
    !progress ? planWork
    : progress.phase === 'work' ? planWork - progress.workElapsed
    : progress.phase === 'break' ? planBreak - progress.breakElapsed
    : 0
  const percent =
    !progress ? 0
    : progress.phase === 'work' ? (progress.workElapsed / planWork) * 100
    : planBreak > 0 ? (progress.breakElapsed / planBreak) * 100
    : 100
  const clock = formatClock(remaining)

  // Время в заголовке вкладки
  const isRunning = active?.status === 'RUNNING'
  useEffect(() => {
    if (!isRunning) return
    const original = document.title
    document.title = `${clock} · TempApp`
    return () => {
      document.title = original
    }
  }, [isRunning, clock])

  const phaseLabel = !active
    ? 'Готов к работе'
    : active.status === 'PAUSED'
      ? 'Пауза'
      : progress?.phase === 'break'
        ? 'Перерыв'
        : 'Работа'

  const activeTask = taskTitle(active?.taskId ?? null)

  return (
    <div className="page">
      <div className="page-header">
        <h1>Pomodoro</h1>
        <button className="btn btn-secondary" onClick={() => setShowSettings((v) => !v)}>
          {showSettings ? 'Скрыть настройки' : 'Настройки'}
        </button>
      </div>

      {showSettings && (
        <section className="panel">
          <h2>Настройки</h2>
          <PomodoroSettingsForm
            settings={settings}
            onSave={(s) => {
              saveSettings(s)
              setSettings(s)
            }}
          />
          <p className="muted">Настройки хранятся в этом браузере и применяются к новым сессиям.</p>
        </section>
      )}

      <section className="panel pomodoro-card">
        <div className={`timer-phase phase-${active ? (active.status === 'PAUSED' ? 'paused' : progress?.phase) : 'idle'}`}>
          {phaseLabel}
        </div>
        <div className="timer-clock">{clock}</div>
        <div className="progress">
          <div className="progress-bar" style={{ width: `${Math.min(100, percent)}%` }} />
        </div>

        {active ? (
          <>
            {activeTask && <p className="muted">Задача: {activeTask}</p>}
            <div className="pomodoro-actions">
              {active.status === 'RUNNING' ? (
                <button className="btn" disabled={busy} onClick={() => void pause()}>
                  Пауза
                </button>
              ) : (
                <button className="btn" disabled={busy} onClick={() => void resume()}>
                  Продолжить
                </button>
              )}
              <button className="btn btn-secondary" disabled={busy} onClick={() => void finish()}>
                {progress?.phase === 'break' ? 'Пропустить перерыв' : 'Завершить досрочно'}
              </button>
              <button className="btn btn-danger" disabled={busy} onClick={() => void cancel()}>
                Отменить
              </button>
            </div>
          </>
        ) : (
          <>
            <label className="field pomodoro-task">
              Задача (необязательно)
              <select value={taskId} onChange={(e) => setTaskId(e.target.value)}>
                <option value="">Без задачи</option>
                {tasks
                  .filter((t) => t.status === 'NEW' || t.status === 'IN_PROGRESS')
                  .map((t) => (
                    <option key={t.id} value={t.id}>{t.title}</option>
                  ))}
              </select>
            </label>
            <p className="muted">
              Работа {settings.workMinutes} мин, затем {nextBreakIsLong ? 'длинный ' : ''}перерыв {nextBreakMinutes} мин.
            </p>
            <div className="pomodoro-actions">
              <button className="btn" disabled={busy || sessionsQ.isLoading} onClick={() => void start()}>
                Начать
              </button>
            </div>
          </>
        )}

        {error && <p className="form-error">{error}</p>}
        {sessionsQ.isError && <p className="form-error">{getErrorMessage(sessionsQ.error)}</p>}
      </section>

      <section className="panel">
        <h2>Сегодня</h2>
        <p className="muted">
          Завершено сессий: {completedToday.length}, время работы: {formatDuration(workToday)}.
        </p>
        {startedToday.length === 0 ? (
          <p className="muted">Сегодня сессий ещё не было.</p>
        ) : (
          <ul className="list">
            {startedToday.map((s) => (
              <li key={s.id}>
                <div>
                  <strong>
                    {new Date(s.startedAt).toLocaleTimeString('ru-RU', { hour: '2-digit', minute: '2-digit' })}
                  </strong>
                  <span className="muted"> · {taskTitle(s.taskId) ?? 'Без задачи'}</span>
                </div>
                <span className="muted">
                  {statusLabels[s.status]}
                  {s.status === 'COMPLETED' && ` · ${formatDuration(s.actualWorkSeconds ?? 0)}`}
                </span>
              </li>
            ))}
          </ul>
        )}
      </section>
    </div>
  )
}