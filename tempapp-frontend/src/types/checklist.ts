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

export interface ChecklistItemUpdateRequest {
  content: string
  completed?: boolean
  position?: number
}