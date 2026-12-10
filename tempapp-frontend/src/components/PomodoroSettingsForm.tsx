import { useState, type FormEvent } from 'react';
import type { PomodoroSettings } from '../utils/pomodoroSettings';

const fields: { key: keyof PomodoroSettings; label: string; min: number; max: number }[] = [
  { key: 'workMinutes', label: 'Работа, минут', min: 1, max: 180 },
  { key: 'breakMinutes', label: 'Короткий перерыв, минут', min: 0, max: 60 },
  { key: 'longBreakMinutes', label: 'Длинный перерыв, минут', min: 0, max: 120 },
  { key: 'longBreakEvery', label: 'Длинный перерыв после каждой N-й сессии (0 — выключить)', min: 0, max: 12 },
]

interface Props {
  settings: PomodoroSettings
  onSave: (settings: PomodoroSettings) => void
}

export function PomodoroSettingsForm({ settings, onSave }: Props) {
  const [draft, setDraft] = useState<Record<keyof PomodoroSettings, string>>({
    workMinutes: String(settings.workMinutes),
    breakMinutes: String(settings.breakMinutes),
    longBreakMinutes: String(settings.longBreakMinutes),
    longBreakEvery: String(settings.longBreakEvery),
  })
  const [error, setError] = useState<string | null>(null)
  const [saved, setSaved] = useState(false)

  const submit = (e: FormEvent) => {
    e.preventDefault()
    const parsed = {} as PomodoroSettings
    for (const f of fields) {
      const value = draft[f.key]
      if (!/^\d+$/.test(value) || Number(value) < f.min || Number(value) > f.max) {
        setError(`«${f.label}»: введите целое число от ${f.min} до ${f.max}.`)
        return
      }
      parsed[f.key] = Number(value)
    }
    setError(null)
    onSave(parsed)
    setSaved(true)
    window.setTimeout(() => setSaved(false), 2000)
  }

  return (
    <form className="form" onSubmit={submit} noValidate>
      {fields.map((f) => (
        <label key={f.key} className="field">
          {f.label}
          <input
            type="text"
            inputMode="numeric"
            value={draft[f.key]}
            onChange={(e) => setDraft((d) => ({ ...d, [f.key]: e.target.value }))}
          />
        </label>
      ))}
      {error && <p className="form-error">{error}</p>}
      <div className="modal-actions">
        {saved && <span className="muted">Сохранено</span>}
        <button type="submit" className="btn">
          Сохранить
        </button>
      </div>
    </form>
  )
}