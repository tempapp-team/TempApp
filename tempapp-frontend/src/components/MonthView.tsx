import { itemOverlapsDay, startOfMonth, startOfWeek, type CalendarItem } from '../utils/calendar'
import { addDays, isSameLocalDay } from '../utils/dates'

const MAX_VISIBLE = 3

interface Props {
  anchor: Date
  items: CalendarItem[]
  onItemClick: (item: CalendarItem) => void
  onDayClick: (day: Date) => void
  onMore: (day: Date) => void
}

export function MonthView({ anchor, items, onItemClick, onDayClick, onMore }: Props) {
  const first = startOfWeek(startOfMonth(anchor))
  const days = Array.from({ length: 42 }, (_, i) => addDays(first, i))
  const now = new Date()

  return (
    <div className="month panel">
      <div className="month-head">
        {days.slice(0, 7).map((d) => (
          <div key={d.getTime()}>{d.toLocaleDateString('ru-RU', { weekday: 'short' })}</div>
        ))}
      </div>
      <div className="month-grid">
        {days.map((day) => {
          const dayItems = items
            .filter((i) => itemOverlapsDay(i, day))
            .sort((a, b) => a.start.getTime() - b.start.getTime())
          const outside = day.getMonth() !== anchor.getMonth()
          return (
            <div
              key={day.getTime()}
              className={`month-cell${outside ? ' outside' : ''}`}
              onClick={() => onDayClick(day)}
            >
              <div className={isSameLocalDay(day, now) ? 'month-num today' : 'month-num'}>
                {day.getDate()}
              </div>
              {dayItems.slice(0, MAX_VISIBLE).map((item) => (
                <div
                  key={item.key}
                  className={`chip chip-${item.kind}`}
                  style={item.kind === 'event' ? { background: item.color } : { borderColor: item.color }}
                  onClick={(e) => {
                    e.stopPropagation()
                    onItemClick(item)
                  }}
                  title={item.title}
                >
                  {item.title}
                </div>
              ))}
              {dayItems.length > MAX_VISIBLE && (
                <button
                  className="more-link"
                  onClick={(e) => {
                    e.stopPropagation()
                    onMore(day)
                  }}
                >
                  +{dayItems.length - MAX_VISIBLE} ещё
                </button>
              )}
            </div>
          )
        })}
      </div>
    </div>
  )
}