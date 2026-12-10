import type { } from '../types'
import { api } from './client'

export interface Tag {
  id: string
  name: string
  createdAt: string
}

export async function getTags(): Promise<Tag[]> {
  const { data } = await api.get<Tag[]>('/tags')
  return data
}

export async function createTag(payload: { name: string }): Promise<Tag> {
  const { data } = await api.post<Tag>('/tags', payload)
  return data
}

export async function updateTag(id: string, payload: { name: string }): Promise<Tag> {
  const { data } = await api.put<Tag>(`/tags/${id}`, payload)
  return data
}

export async function deleteTag(id: string): Promise<void> {
  await api.delete(`/tags/${id}`)
}

export async function getTaskTags(taskId: string): Promise<Tag[]> {
  const { data } = await api.get<Tag[]>(`/tasks/${taskId}/tags`)
  return data
}

export async function addTagToTask(taskId: string, tagId: string): Promise<void> {
  await api.post(`/tasks/${taskId}/tags/${tagId}`)
}

export async function removeTagFromTask(taskId: string, tagId: string): Promise<void> {
  await api.delete(`/tasks/${taskId}/tags/${tagId}`)
}