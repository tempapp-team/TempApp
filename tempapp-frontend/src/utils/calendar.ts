import type { CalendarEvent, Task } from '../types'
import { addDays } from './dates'

export const WEEK_STARTS_ON = 1 // 1 — понедельник, 0 — воскресенье
export const DEFAULT_EVENT_COLOR = '#4f46e5'
export const TASK_COLOR = '#f59e0b'

export type CalendarView = 'day' | 'week' | 'month'

export interface CalendarItem {
  key: string
  kind: 'event' | 'task'
  title: string
  start: Date
  end: Date
  color: string
  event?: CalendarEvent
  task?: Task
}

export function startOfDay(d: Date): Date {
  const r = new Date(d)
  r.setHours(0, 0, 0, 0)
  return r
}

export function startOfWeek(d: Date): Date {
  const r = startOfDay(d)
  r.setDate(r.getDate() - ((r.getDay() - WEEK_STARTS_ON + 7) % 7))
  return r
}

export function startOfMonth(d: Date): Date {
  return new Date(d.getFullYear(), d.getMonth(), 1)
}

export function addMonths(d: Date, n: number): Date {
  return new Date(d.getFullYear(), d.getMonth() + n, 1)
}

// Диапазон [start, end): end не входит
export function getVisibleRange(view: CalendarView, anchor: Date) {
  if (view === 'day') {
    const start = startOfDay(anchor)
    return { start, end: addDays(start, 1) }
  }
  if (view === 'week') {
    const start = startOfWeek(anchor)
    return { start, end: addDays(start, 7) }
  }
  const start = startOfWeek(startOfMonth(anchor))
  return { start, end: addDays(start, 42) }
}

function shift(date: Date, rule: string, n: number): Date {
  const r = new Date(date)
  if (rule === 'DAILY') {
    r.setDate(r.getDate() + n)
  } else if (rule === 'WEEKLY') {
    r.setDate(r.getDate() + 7 * n)
  } else {
    const day = r.getDate()
    r.setDate(1)
    r.setMonth(r.getMonth() + n)
    const last = new Date(r.getFullYear(), r.getMonth() + 1, 0).getDate()
    r.setDate(Math.min(day, last))
  }
  return r
}

const RULES = ['DAILY', 'WEEKLY', 'MONTHLY']

export function expandEvents(events: CalendarEvent[], rangeStart: Date, rangeEnd: Date): CalendarItem[] {
  const items: CalendarItem[] = []
  const from = rangeStart.getTime()
  const to = rangeEnd.getTime()

  for (const event of events) {
    const start = new Date(event.startAt)
    const duration = new Date(event.endAt).getTime() - start.getTime()
    const rule = event.recurrenceRule?.toUpperCase() ?? ''
    const color = event.color || DEFAULT_EVENT_COLOR

    const push = (occStart: Date) => {
      const occEnd = new Date(occStart.getTime() + duration)
      if (occStart.getTime() < to && occEnd.getTime() > from) {
        items.push({
          key: `${event.id}:${occStart.getTime()}`,
          kind: 'event',
          title: event.title,
          start: occStart,
          end: occEnd,
          color,
          event,
        })
      }
    }

    if (!RULES.includes(rule)) {
      push(start)
      continue
    }
    for (let n = 0; n < 5000; n++) {
      const occStart = shift(start, rule, n)
      if (occStart.getTime() >= to) break
      push(occStart)
    }
  }
  return items
}

export function taskItems(tasks: Task[]): CalendarItem[] {
  return tasks
    .filter((t) => t.dueAt && (t.status === 'NEW' || t.status === 'IN_PROGRESS'))
    .map((t) => {
      const start = new Date(t.dueAt!)
      return {
        key: `task:${t.id}`,
        kind: 'task' as const,
        title: t.title,
        start,
        end: new Date(start.getTime() + (t.estimatedDurationMinutes ?? 30) * 60000),
        color: TASK_COLOR,
        task: t,
      }
    })
}

export function itemOverlapsDay(item: CalendarItem, day: Date): boolean {
  const s = startOfDay(day).getTime()
  const e = addDays(startOfDay(day), 1).getTime()
  return item.start.getTime() < e && item.end.getTime() > s
}

export interface Segment {
  item: CalendarItem
  start: number
  end: number
}

// Раскладка пересекающихся блоков по «дорожкам»
export function layoutSegments(segments: Segment[]) {
  const sorted = [...segments].sort((a, b) => a.start - b.start)
  const result: { seg: Segment; lane: number; lanes: number }[] = []
  let cluster: { seg: Segment; lane: number }[] = []
  let laneEnds: number[] = []
  let clusterEnd = 0

  const flush = () => {
    const lanes = laneEnds.length
    cluster.forEach((c) => result.push({ ...c, lanes }))
    cluster = []
    laneEnds = []
  }

  for (const seg of sorted) {
    const end = Math.max(seg.end, seg.start + 30 * 60000)
    if (cluster.length && seg.start >= clusterEnd) flush()
    let lane = laneEnds.findIndex((e) => e <= seg.start)
    if (lane === -1) {
      lane = laneEnds.length
      laneEnds.push(end)
    } else {
      laneEnds[lane] = end
    }
    cluster.push({ seg, lane })
    clusterEnd = Math.max(clusterEnd, end)
  }
  flush()
  return result
}