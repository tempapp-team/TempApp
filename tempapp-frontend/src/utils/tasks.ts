import type { TaskUpdateRequest } from '../api/tasks'
import type { Task } from '../types'

export function toUpdateRequest(
  task: Task,
  patch: Partial<TaskUpdateRequest> = {},
): TaskUpdateRequest {
  return {
    title: task.title,
    description: task.description,
    status: task.status,
    priority: task.priority,
    important: task.important,
    urgent: task.urgent,
    dueAt: task.dueAt,
    estimatedDurationMinutes: task.estimatedDurationMinutes,
    recurrenceRule: task.recurrenceRule,
    ...patch,
  }
}