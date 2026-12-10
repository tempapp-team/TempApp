import { WEEK_STARTS_ON } from './calendar'

// Все даты здесь — строки YYYY-MM-DD в UTC, как их считает бэкенд
export function utcToday(): string {
  return new Date().toISOString().slice(0, 10)
}

export function addDaysIso(date: string, days: number): string {
  const d = new Date(`${date}T00:00:00Z`)
  d.setUTCDate(d.getUTCDate() + days)
  return d.toISOString().slice(0, 10)
}

export function startOfWeekIso(date: string): string {
  const d = new Date(`${date}T00:00:00Z`)
  const diff = (d.getUTCDay() - WEEK_STARTS_ON + 7) % 7
  return addDaysIso(date, -diff)
}

export function formatIsoDate(date: string, options: Intl.DateTimeFormatOptions): string {
  return new Date(`${date}T00:00:00Z`).toLocaleDateString('ru-RU', { ...options, timeZone: 'UTC' })
}