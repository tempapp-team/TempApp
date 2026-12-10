import type { Task, TaskStatus } from '../types'
import { taskStatusLabels } from '../utils/labels'
import { DropColumn } from './DropColumn'
import { TaskCard } from './TaskCard'

const columns: TaskStatus[] = ['NEW', 'IN_PROGRESS', 'COMPLETED', 'CANCELLED']

interface Props {
  tasks: Task[]
  onMove: (task: Task, status: TaskStatus) => void
  onEdit: (task: Task) => void
}

export function KanbanBoard({ tasks, onMove, onEdit }: Props) {
  const byId = new Map(tasks.map((t) => [t.id, t]))

  return (
    <div className="kanban-board">
      {columns.map((status) => {
        const items = tasks.filter((t) => t.status === status)
        return (
          <DropColumn
            key={status}
            title={taskStatusLabels[status]}
            count={items.length}
            onDropTask={(id) => {
              const task = byId.get(id)
              if (task && task.status !== status) onMove(task, status)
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