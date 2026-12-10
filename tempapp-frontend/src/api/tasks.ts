import type { RecurrenceRule, Task, TaskPriority, TaskStatus } from '../types'
import { api } from './client'

export interface TaskListParams {
  status?: TaskStatus
  priority?: TaskPriority
  sortBy?: string
  direction?: 'asc' | 'desc'
}

export interface TaskCreateRequest {
  title: string
  description?: string | null
  priority?: TaskPriority | null
  important: boolean
  urgent: boolean
  dueAt?: string | null
  estimatedDurationMinutes?: number | null
  recurrenceRule?: RecurrenceRule | null
  parentTaskId?: string | null
}

export interface TaskUpdateRequest {
  title: string
  description: string | null
  status: TaskStatus
  priority: TaskPriority
  important: boolean
  urgent: boolean
  dueAt: string | null
  estimatedDurationMinutes: number | null
  recurrenceRule: RecurrenceRule | null
}

export async function getTasks(params?: TaskListParams): Promise<Task[]> {
  const { data } = await api.get<Task[]>('/tasks', { params })
  return data
}

export async function getTask(id: string): Promise<Task> {
  const { data } = await api.get<Task>(`/tasks/${id}`)
  return data
}

export async function getSubtasks(id: string): Promise<Task[]> {
  const { data } = await api.get<Task[]>(`/tasks/${id}/subtasks`)
  return data
}

export async function createTask(payload: TaskCreateRequest): Promise<Task> {
  const { data } = await api.post<Task>('/tasks', payload)
  return data
}

export async function updateTask(id: string, payload: TaskUpdateRequest): Promise<Task> {
  const { data } = await api.put<Task>(`/tasks/${id}`, payload)
  return data
}

export async function deleteTask(id: string): Promise<void> {
  await api.delete(`/tasks/${id}`)
}