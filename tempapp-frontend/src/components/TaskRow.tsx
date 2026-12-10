import { useUse24h } from '../hooks/useUse24h'
import type { Task, TaskStatus } from '../types'
import { formatDateTime } from '../utils/dates'
import { taskPriorityLabels, taskStatusLabels } from '../utils/labels'

interface Handlers {
  onStatusChange: (task: Task, status: TaskStatus) => void
  onEdit: (task: Task) => void
  onAddSubtask: (task: Task) => void
  onDelete: (task: Task) => void
}

interface Props extends Handlers {
  task: Task
  childrenByParent: Map<string, Task[]>
  depth?: number
}

const recurrenceLabels: Record<string, string> = {
  DAILY: 'Ежедневно',
  WEEKLY: 'Еженедельно',
  MONTHLY: 'Ежемесячно',
}

export function TaskRow({ task, childrenByParent, depth = 0, ...handlers }: Props) {
    const use24h = useUse24h()
    const { onStatusChange, onEdit, onAddSubtask, onDelete } = handlers
  const subtasks = childrenByParent.get(task.id) ?? []
  const done = task.status === 'COMPLETED'
  const active = task.status === 'NEW' || task.status === 'IN_PROGRESS'
  const overdue = active && task.dueAt !== null && new Date(task.dueAt) < new Date()

  return (
    <>
      <div
        className={`task-row${done || task.status === 'CANCELLED' ? ' task-done' : ''}`}
        style={{ marginLeft: depth * 28 }}
      >
        <input
          type="checkbox"
          checked={done}
          onChange={() => onStatusChange(task, done ? 'NEW' : 'COMPLETED')}
          aria-label="Выполнена"
        />

        <div className="task-main">
          <div className="task-title">{task.title}</div>
          {task.description && <div className="muted task-desc">{task.description}</div>}
          <div className="task-meta">
            <span className={`badge badge-${task.priority.toLowerCase()}`}>
              {taskPriorityLabels[task.priority]}
            </span>
            {task.important && <span className="badge badge-flag">Важная</span>}
            {task.urgent && <span className="badge badge-flag">Срочная</span>}
            {task.recurrenceRule && (
              <span className="badge">{recurrenceLabels[task.recurrenceRule] ?? task.recurrenceRule}</span>
            )}
            {task.estimatedDurationMinutes && (
              <span className="badge">{task.estimatedDurationMinutes} мин</span>
            )}
            {task.dueAt && (
              <span className={overdue ? 'due due-overdue' : 'due'}>
                {overdue ? 'Просрочено: ' : 'До '}
                {formatDateTime(task.dueAt, use24h)}
              </span>
            )}
          </div>
        </div>

        <select
          className="status-select"
          value={task.status}
          onChange={(e) => onStatusChange(task, e.target.value as TaskStatus)}
        >
          {Object.entries(taskStatusLabels).map(([value, label]) => (
            <option key={value} value={value}>{label}</option>
          ))}
        </select>

        <div className="task-actions">
          <button className="btn btn-secondary btn-small" onClick={() => onAddSubtask(task)}>
            + Подзадача
          </button>
          <button className="btn btn-secondary btn-small" onClick={() => onEdit(task)}>
            Изменить
          </button>
          <button className="btn btn-danger btn-small" onClick={() => onDelete(task)}>
            Удалить
          </button>
        </div>
      </div>

      {subtasks.map((child) => (
        <TaskRow
          key={child.id}
          task={child}
          childrenByParent={childrenByParent}
          depth={depth + 1}
          {...handlers}
        />
      ))}
    </>
  )
}