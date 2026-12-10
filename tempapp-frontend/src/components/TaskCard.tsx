import { useUse24h } from '../hooks/useUse24h'
import type { Task } from '../types'
import { formatDateTime } from '../utils/dates'
import { TASK_DRAG_TYPE } from '../utils/dnd'
import { taskPriorityLabels } from '../utils/labels'

interface Props {
  task: Task
  onEdit: (task: Task) => void
}

export function TaskCard({ task, onEdit }: Props) {
    const use24h = useUse24h()
    const active = task.status === 'NEW' || task.status === 'IN_PROGRESS'
    const overdue = active && task.dueAt !== null && new Date(task.dueAt) < new Date()

  return (
    <div
      className="task-card"
      draggable
      onDragStart={(e) => {
        e.dataTransfer.setData(TASK_DRAG_TYPE, task.id)
        e.dataTransfer.effectAllowed = 'move'
      }}
      onClick={() => onEdit(task)}
    >
      <div className="task-title">{task.title}</div>
      <div className="task-meta">
        <span className={`badge badge-${task.priority.toLowerCase()}`}>
          {taskPriorityLabels[task.priority]}
        </span>
        {task.parentTaskId && <span className="badge">Подзадача</span>}
        {task.recurrenceRule && <span className="badge">Повтор</span>}
        {task.dueAt && (
            <span className={overdue ? 'due due-overdue' : 'due'}>{formatDateTime(task.dueAt, use24h)}</span>        )}
      </div>
    </div>
  )
}