import { api } from './client'

export interface Checklist {
  id: string
  taskId: string
  title: string
  position: number | null
  createdAt: string
}

export interface ChecklistItem {
  id: string
  checklistId: string
  content: string
  completed: boolean
  position: number | null
  completedAt: string | null
  createdAt: string
}

export async function getChecklists(taskId: string): Promise<Checklist[]> {
  const { data } = await api.get<Checklist[]>(`/tasks/${taskId}/checklists`)
  return data
}

export async function createChecklist(
  taskId: string,
  payload: { title: string; position?: number },
): Promise<Checklist> {
  const { data } = await api.post<Checklist>(`/tasks/${taskId}/checklists`, payload)
  return data
}

export async function updateChecklist(
  id: string,
  payload: { title: string; position?: number },
): Promise<Checklist> {
  const { data } = await api.put<Checklist>(`/checklists/${id}`, payload)
  return data
}

export async function deleteChecklist(id: string): Promise<void> {
  await api.delete(`/checklists/${id}`)
}

export async function getChecklistItems(checklistId: string): Promise<ChecklistItem[]> {
  const { data } = await api.get<ChecklistItem[]>(`/checklists/${checklistId}/items`)
  return data
}

export async function createChecklistItem(
  checklistId: string,
  payload: { content: string; position?: number },
): Promise<ChecklistItem> {
  const { data } = await api.post<ChecklistItem>(`/checklists/${checklistId}/items`, payload)
  return data
}

export async function updateChecklistItem(
  checklistId: string,
  itemId: string,
  payload: { content: string; completed?: boolean; position?: number },
): Promise<ChecklistItem> {
  const { data } = await api.put<ChecklistItem>(`/checklists/${checklistId}/items/${itemId}`, payload)
  return data
}

export async function deleteChecklistItem(checklistId: string, itemId: string): Promise<void> {
  await api.delete(`/checklists/${checklistId}/items/${itemId}`)
}