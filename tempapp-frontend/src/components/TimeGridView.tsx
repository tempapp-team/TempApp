import { useEffect, useRef } from 'react'
import {
    layoutSegments,
    startOfDay,
    type CalendarItem,
    type Segment,
} from '../utils/calendar'
import { addDays, isSameLocalDay } from '../utils/dates'

const HOUR_H = 48
const hours = Array.from({ length: 24 }, (_, h) => h)

interface Props {
  days: Date[]
  items: CalendarItem[]
  onItemClick: (item: CalendarItem) => void
  onSlotClick: (start: Date) => void
}

function DayColumn({
  day,
  items,
  onItemClick,
  onSlotClick,
}: Omit<Props, 'days'> & { day: Date }) {
  const dayStart = startOfDay(day).getTime()
  const dayEnd = addDays(startOfDay(day), 1).getTime()

  const segments: Segment[] = items
    .filter((i) => i.start.getTime() < dayEnd && i.end.getTime() > dayStart)
    .map((item) => ({
      item,
      start: Math.max(item.start.getTime(), dayStart),
      end: Math.min(item.end.getTime(), dayEnd),
    }))

  return (
    <div
      className="tg-col"
      onClick={(e) => {
        if (e.target !== e.currentTarget) return
        const rect = e.currentTarget.getBoundingClientRect()
        const hour = Math.floor((e.clientY - rect.top) / HOUR_H)
        const start = startOfDay(day)
        start.setHours(hour)
        onSlotClick(start)
      }}
    >
      {layoutSegments(segments).map(({ seg, lane, lanes }) => (
        <div
          key={seg.item.key}
          className={`tg-item tg-${seg.item.kind}`}
          style={{
            top: ((seg.start - dayStart) / 3600000) * HOUR_H,
            height: Math.max(((seg.end - seg.start) / 3600000) * HOUR_H, 22),
            left: `${(lane / lanes) * 100}%`,
            width: `${100 / lanes}%`,
            ...(seg.item.kind === 'event'
              ? { background: seg.item.color }
              : { borderColor: seg.item.color }),
          }}
          onClick={(e) => {
            e.stopPropagation()
            onItemClick(seg.item)
          }}
          title={seg.item.title}
        >
          <span className="tg-item-time">
            {seg.item.start.toLocaleTimeString('ru-RU', { hour: '2-digit', minute: '2-digit' })}
          </span>{' '}
          {seg.item.title}
        </div>
      ))}
    </div>
  )
}

export function TimeGridView({ days, items, onItemClick, onSlotClick }: Props) {
  const scrollRef = useRef<HTMLDivElement>(null)
  const now = new Date()
  const columns = { gridTemplateColumns: `56px repeat(${days.length}, 1fr)` }

  useEffect(() => {
    if (scrollRef.current) scrollRef.current.scrollTop = 8 * HOUR_H
  }, [])

  return (
    <div className="tg panel">
      <div className="tg-head" style={columns}>
        <div />
        {days.map((d) => (
          <div key={d.getTime()} className={isSameLocalDay(d, now) ? 'tg-day-head today' : 'tg-day-head'}>
            {d.toLocaleDateString('ru-RU', { weekday: 'short' })} {d.getDate()}
          </div>
        ))}
      </div>
      <div className="tg-scroll" ref={scrollRef}>
        <div className="tg-body" style={{ ...columns, height: 24 * HOUR_H }}>
          <div>
            {hours.map((h) => (
              <div key={h} className="tg-hour-label" style={{ height: HOUR_H }}>
                {String(h).padStart(2, '0')}:00
              </div>
            ))}
          </div>
          {days.map((d) => (
            <DayColumn
              key={d.getTime()}
              day={d}
              items={items}
              onItemClick={onItemClick}
              onSlotClick={onSlotClick}
            />
          ))}
        </div>
      </div>
    </div>
  )
}