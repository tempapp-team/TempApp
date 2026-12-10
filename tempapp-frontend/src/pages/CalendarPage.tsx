import { useQuery } from '@tanstack/react-query'
import { useMemo, useState } from 'react'
import { getEvents } from '../api/events'
import { getTasks } from '../api/tasks'
import { EventFormModal } from '../components/EventFormModal'
import { MonthView } from '../components/MonthView'
import { TaskFormModal } from '../components/TaskFormModal'
import { TimeGridView } from '../components/TimeGridView'
import type { CalendarEvent, Task } from '../types'
import {
    addMonths,
    expandEvents,
    getVisibleRange,
    itemOverlapsDay,
    startOfDay,
    startOfWeek,
    taskItems,
    type CalendarItem,
    type CalendarView,
} from '../utils/calendar'
import { addDays } from '../utils/dates'
import { getErrorMessage } from '../utils/errors'

type ModalState =
  | { type: 'event-create'; start: Date; end: Date }
  | { type: 'event-edit'; event: CalendarEvent }
  | { type: 'task-edit'; task: Task }
  | null

const viewLabels: Record<CalendarView, string> = { day: 'День', week: 'Неделя', month: 'Месяц' }

function rangeTitle(view: CalendarView, anchor: Date, start: Date, end: Date): string {
  if (view === 'month') {
    return anchor.toLocaleDateString('ru-RU', { month: 'long', year: 'numeric' })
  }
  if (view === 'day') {
    return anchor.toLocaleDateString('ru-RU', { weekday: 'long', day: 'numeric', month: 'long', year: 'numeric' })
  }
  const last = addDays(end, -1)
  const fmt = (d: Date) => d.toLocaleDateString('ru-RU', { day: 'numeric', month: 'short' })
  return `${fmt(start)} – ${fmt(last)} ${last.getFullYear()}`
}

export default function CalendarPage() {
  const [view, setView] = useState<CalendarView>('week')
  const [anchor, setAnchor] = useState(() => new Date())
  const [showTasks, setShowTasks] = useState(true)
  const [modal, setModal] = useState<ModalState>(null)

  const eventsQ = useQuery({ queryKey: ['events', 'all'], queryFn: getEvents })
  const tasksQ = useQuery({ queryKey: ['tasks'], queryFn: () => getTasks() })

  const range = useMemo(() => getVisibleRange(view, anchor), [view, anchor])

  const items = useMemo<CalendarItem[]>(() => {
    const list = expandEvents(eventsQ.data ?? [], range.start, range.end)
    if (showTasks) {
      list.push(
        ...taskItems(tasksQ.data ?? []).filter(
          (i) => i.start < range.end && i.end > range.start,
        ),
      )
    }
    return list
  }, [eventsQ.data, tasksQ.data, showTasks, range])

  const days =
    view === 'day'
      ? [startOfDay(anchor)]
      : Array.from({ length: 7 }, (_, i) => addDays(startOfWeek(anchor), i))

  const shift = (dir: 1 | -1) =>
    setAnchor((a) =>
      view === 'month' ? addMonths(a, dir) : addDays(a, (view === 'week' ? 7 : 1) * dir),
    )

  const openItem = (item: CalendarItem) => {
    if (item.event) setModal({ type: 'event-edit', event: item.event })
    else if (item.task) setModal({ type: 'task-edit', task: item.task })
  }

  const createAt = (start: Date) =>
    setModal({ type: 'event-create', start, end: new Date(start.getTime() + 3600000) })

  const goToDay = (day: Date) => {
    setAnchor(day)
    setView('day')
  }

  return (
    <div className="page">
      <div className="page-header">
        <h1>Календарь</h1>
        <button className="btn" onClick={() => createAt(new Date(new Date().setMinutes(0, 0, 0)))}>
          + Событие
        </button>
      </div>

      <div className="calendar-toolbar">
        <div className="calendar-nav">
          <button className="btn btn-secondary" onClick={() => shift(-1)}>‹</button>
          <button className="btn btn-secondary" onClick={() => setAnchor(new Date())}>Сегодня</button>
          <button className="btn btn-secondary" onClick={() => shift(1)}>›</button>
        </div>
        <strong className="calendar-title">{rangeTitle(view, anchor, range.start, range.end)}</strong>
        <div className="segmented">
          {(Object.keys(viewLabels) as CalendarView[]).map((v) => (
            <button
              key={v}
              className={v === view ? 'segmented-btn active' : 'segmented-btn'}
              onClick={() => setView(v)}
            >
              {viewLabels[v]}
            </button>
          ))}
        </div>
        <label className="checkbox">
          <input type="checkbox" checked={showTasks} onChange={(e) => setShowTasks(e.target.checked)} />
          Показывать задачи
        </label>
      </div>

      {eventsQ.isError && <p className="form-error">{getErrorMessage(eventsQ.error)}</p>}
      {tasksQ.isError && <p className="form-error">{getErrorMessage(tasksQ.error)}</p>}

      {view === 'month' ? (
        <MonthView
          anchor={anchor}
          items={items}
          onItemClick={openItem}
          onDayClick={(d) => {
            const start = new Date(d)
            start.setHours(9, 0, 0, 0)
            createAt(start)
          }}
          onMore={goToDay}
        />
      ) : (
        <TimeGridView
          days={days}
          items={items.filter((i) => days.some((d) => itemOverlapsDay(i, d)))}
          onItemClick={openItem}
          onSlotClick={createAt}
        />
      )}

      {modal?.type === 'event-create' && (
        <EventFormModal defaultStart={modal.start} defaultEnd={modal.end} onClose={() => setModal(null)} />
      )}
      {modal?.type === 'event-edit' && (
        <EventFormModal event={modal.event} onClose={() => setModal(null)} />
      )}
      {modal?.type === 'task-edit' && (
        <TaskFormModal mode="edit" task={modal.task} onClose={() => setModal(null)} />
      )}
    </div>
  )
}