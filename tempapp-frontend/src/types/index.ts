// ===== Авторизация =====
export interface LoginRequest {
    email: string
    password: string
  }
  
  export interface LoginResponse {
    accessToken: string
    refreshToken: string
  }
  
  export interface RegisterRequest {
    email: string
    password: string
    displayName: string
    timezone?: string
  }
  
  export interface User {
    id: string
    email: string
    displayName: string
    timezone: string
    createdAt: string
  }
  
  // ===== Задачи =====
  export type TaskStatus = 'NEW' | 'IN_PROGRESS' | 'COMPLETED' | 'CANCELLED'
  export type TaskPriority = 'LOW' | 'MEDIUM' | 'HIGH'
  export type RecurrenceRule = 'DAILY' | 'WEEKLY' | 'MONTHLY'
  
  export interface Task {
    id: string
    parentTaskId: string | null
    title: string
    description: string | null
    status: TaskStatus
    priority: TaskPriority
    important: boolean
    urgent: boolean
    dueAt: string | null
    estimatedDurationMinutes: number | null
    recurrenceRule: RecurrenceRule | null
    completedAt: string | null
    createdAt: string
    updatedAt: string
    recurrenceGroupId: string | null
  }
  
  // ===== Календарь =====
  export interface CalendarEvent {
    id: string
    title: string
    description: string | null
    location: string | null
    color: string | null
    startAt: string
    endAt: string
    recurrenceRule: string | null
    createdAt: string
    updatedAt: string
  }
  
  // ===== Pomodoro =====
  export interface DailyStats {
    date: string
    completedSessions: number
    totalWorkSeconds: number
    totalBreakSeconds: number
  }