import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { useState, type FormEvent, type ReactNode } from 'react'
import {
    getNotificationSettings,
    updateNotificationSettings,
    type NotificationSettings,
} from '../api/notifications'
import { getErrorMessage } from '../utils/errors'

interface FormState {
  notifyNewTasks: boolean
  notifyDeadlines: boolean
  notifyCompletedTasks: boolean
  notifyRescheduledTasks: boolean
  notifyEvents: boolean
  notifyRest: boolean
  deadline24h: boolean
  deadline1h: boolean
  deadline15m: boolean
  quietEnabled: boolean
  quietStart: string
  quietEnd: string
  maxPerDay: string
  use24HourFormat: boolean
}

type BoolKey = {
  [K in keyof FormState]: FormState[K] extends boolean ? K : never
}[keyof FormState]

function toForm(s: NotificationSettings): FormState {
  return {
    notifyNewTasks: s.notifyNewTasks,
    notifyDeadlines: s.notifyDeadlines,
    notifyCompletedTasks: s.notifyCompletedTasks,
    notifyRescheduledTasks: s.notifyRescheduledTasks,
    notifyEvents: s.notifyEvents,
    notifyRest: s.notifyRest,
    deadline24h: s.deadline24h,
    deadline1h: s.deadline1h,
    deadline15m: s.deadline15m,
    quietEnabled: Boolean(s.quietHoursStart && s.quietHoursEnd),
    quietStart: s.quietHoursStart?.slice(0, 5) ?? '22:00',
    quietEnd: s.quietHoursEnd?.slice(0, 5) ?? '08:00',
    maxPerDay: String(s.maxNotificationsPerDay ?? 20),
    use24HourFormat: s.use24HourFormat,
  }
}

function Toggle(props: {
  label: string
  hint?: string
  checked: boolean
  disabled?: boolean
  onChange: (value: boolean) => void
  children?: ReactNode
}) {
  return (
    <label className={props.disabled ? 'toggle-row disabled' : 'toggle-row'}>
      <input
        type="checkbox"
        checked={props.checked}
        disabled={props.disabled}
        onChange={(e) => props.onChange(e.target.checked)}
      />
      <span>
        <strong>{props.label}</strong>
        {props.hint && <span className="muted toggle-hint">{props.hint}</span>}
      </span>
    </label>
  )
}

function SettingsForm({ initial }: { initial: NotificationSettings }) {
  const queryClient = useQueryClient()
  const [form, setForm] = useState<FormState>(() => toForm(initial))
  const [error, setError] = useState<string | null>(null)
  const [saved, setSaved] = useState(false)

  const save = useMutation({
    mutationFn: updateNotificationSettings,
    onSuccess: (data) => queryClient.setQueryData(['notification-settings'], data),
  })

  const setBool = (key: BoolKey) => (value: boolean) => {
    setSaved(false)
    setForm((f) => ({ ...f, [key]: value }))
  }

  const submit = async (e: FormEvent) => {
    e.preventDefault()
    setError(null)
    setSaved(false)

    if (!/^\d+$/.test(form.maxPerDay) || Number(form.maxPerDay) <= 0) {
      setError('Лимит уведомлений в день: введите целое число больше нуля.')
      return
    }
    if (form.quietEnabled && (!form.quietStart || !form.quietEnd)) {
      setError('Для тихих часов укажите начало и конец.')
      return
    }

    try {
      await save.mutateAsync({
        notifyNewTasks: form.notifyNewTasks,
        notifyDeadlines: form.notifyDeadlines,
        notifyCompletedTasks: form.notifyCompletedTasks,
        notifyRescheduledTasks: form.notifyRescheduledTasks,
        notifyEvents: form.notifyEvents,
        notifyRest: form.notifyRest,
        deadline24h: form.deadline24h,
        deadline1h: form.deadline1h,
        deadline15m: form.deadline15m,
        quietHoursStart: form.quietEnabled ? form.quietStart : null,
        quietHoursEnd: form.quietEnabled ? form.quietEnd : null,
        maxNotificationsPerDay: Number(form.maxPerDay),
        use24HourFormat: form.use24HourFormat,
      })
      setSaved(true)
    } catch (err) {
      setError(getErrorMessage(err))
    }
  }

  return (
    <form className="form" onSubmit={submit} noValidate>
      <section className="panel settings-group">
        <h2>О чём уведомлять</h2>
        <Toggle label="Новые задачи" checked={form.notifyNewTasks} onChange={setBool('notifyNewTasks')} />
        <Toggle label="Дедлайны" checked={form.notifyDeadlines} onChange={setBool('notifyDeadlines')} />
        <Toggle
          label="Выполненные задачи"
          checked={form.notifyCompletedTasks}
          onChange={setBool('notifyCompletedTasks')}
        />
        <Toggle
          label="Перенос сроков"
          checked={form.notifyRescheduledTasks}
          onChange={setBool('notifyRescheduledTasks')}
        />
        <Toggle label="События календаря" checked={form.notifyEvents} onChange={setBool('notifyEvents')} />
        <Toggle label="Напоминания об отдыхе (Pomodoro)" checked={form.notifyRest} onChange={setBool('notifyRest')} />
      </section>

      <section className="panel settings-group">
        <h2>Напоминания о дедлайне</h2>
        <Toggle
          label="За 24 часа"
          checked={form.deadline24h}
          disabled={!form.notifyDeadlines}
          onChange={setBool('deadline24h')}
        />
        <Toggle
          label="За 1 час"
          checked={form.deadline1h}
          disabled={!form.notifyDeadlines}
          onChange={setBool('deadline1h')}
        />
        <Toggle
          label="За 15 минут"
          checked={form.deadline15m}
          disabled={!form.notifyDeadlines}
          onChange={setBool('deadline15m')}
        />
        {!form.notifyDeadlines && <p className="muted">Включите уведомления о дедлайнах, чтобы выбрать время.</p>}
      </section>

      <section className="panel settings-group">
        <h2>Тихие часы и лимиты</h2>
        <Toggle
          label="Не беспокоить в тихие часы"
          checked={form.quietEnabled}
          onChange={setBool('quietEnabled')}
        />
        {form.quietEnabled && (
          <div className="field-row">
            <label className="field">
              С
              <input
                type="time"
                value={form.quietStart}
                onChange={(e) => setForm((f) => ({ ...f, quietStart: e.target.value }))}
              />
            </label>
            <label className="field">
              До
              <input
                type="time"
                value={form.quietEnd}
                onChange={(e) => setForm((f) => ({ ...f, quietEnd: e.target.value }))}
              />
            </label>
          </div>
        )}
        <label className="field">
          Максимум уведомлений в день
          <input
            type="text"
            inputMode="numeric"
            value={form.maxPerDay}
            onChange={(e) => setForm((f) => ({ ...f, maxPerDay: e.target.value }))}
          />
        </label>
      </section>

      <section className="panel settings-group">
        <h2>Формат времени</h2>
        <Toggle
          label="24-часовой формат"
          hint="Если выключено, время показывается с AM и PM"
          checked={form.use24HourFormat}
          onChange={setBool('use24HourFormat')}
        />
      </section>

      {error && <p className="form-error">{error}</p>}

      <div className="modal-actions">
        {saved && <span className="muted">Настройки сохранены</span>}
        <button type="submit" className="btn" disabled={save.isPending}>
          {save.isPending ? 'Сохраняем…' : 'Сохранить'}
        </button>
      </div>
    </form>
  )
}

export default function NotificationSettingsPage() {
  const settingsQ = useQuery({
    queryKey: ['notification-settings'],
    queryFn: getNotificationSettings,
  })

  return (
    <div className="page">
      <div className="page-header">
        <h1>Настройки уведомлений</h1>
      </div>

      {settingsQ.isError && <p className="form-error">{getErrorMessage(settingsQ.error)}</p>}
      {settingsQ.isLoading && <p className="muted">Загрузка…</p>}
      {settingsQ.data && <SettingsForm initial={settingsQ.data} />}
    </div>
  )
}