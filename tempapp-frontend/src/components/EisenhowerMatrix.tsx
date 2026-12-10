import type { Task } from '../types'
import { DropColumn } from './DropColumn'
import { TaskCard } from './TaskCard'

const quadrants = [
  { key: 'do', title: 'Важно и срочно', hint: 'Сделать сейчас', important: true, urgent: true },
  { key: 'plan', title: 'Важно, не срочно', hint: 'Запланировать', important: true, urgent: false },
  { key: 'delegate', title: 'Срочно, не важно', hint: 'Быстро закрыть или делегировать', important: false, urgent: true },
  { key: 'drop', title: 'Не важно и не срочно', hint: 'Отложить или убрать', important: false, urgent: false },
]

interface Props {
  tasks: Task[]
  onMove: (task: Task, flags: { important: boolean; urgent: boolean }) => void
  onEdit: (task: Task) => void
}

export function EisenhowerMatrix({ tasks, onMove, onEdit }: Props) {
  const active = tasks.filter((t) => t.status === 'NEW' || t.status === 'IN_PROGRESS')
  const byId = new Map(active.map((t) => [t.id, t]))

  return (
    <div className="matrix-grid">
      {quadrants.map((q) => {
        const items = active.filter((t) => t.important === q.important && t.urgent === q.urgent)
        return (
          <DropColumn
            key={q.key}
            className={`quadrant quadrant-${q.key}`}
            title={q.title}
            hint={q.hint}
            count={items.length}
            onDropTask={(id) => {
              const task = byId.get(id)
              if (task && (task.important !== q.important || task.urgent !== q.urgent)) {
                onMove(task, { important: q.important, urgent: q.urgent })
              }
            }}
          >
            {items.map((task) => (
              <TaskCard key={task.id} task={task} onEdit={onEdit} />
            ))}
          </DropColumn>
        )
      })}
    </div>
  )
}