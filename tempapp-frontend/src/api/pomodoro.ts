import type { DailyStats } from '../types'
import { api } from './client'

export type PomodoroStatus = 'RUNNING' | 'PAUSED' | 'COMPLETED' | 'CANCELLED'

export interface PomodoroSession {
  id: string
  taskId: string | null
  status: PomodoroStatus
  startedAt: string
  pausedAt: string | null
  endedAt: string | null
  plannedWorkSeconds: number | null
  plannedBreakSeconds: number | null
  actualWorkSeconds: number | null
  actualBreakSeconds: number | null
  savePartialResult: boolean
  createdAt: string
}

export async function getDailyStats(date: string): Promise<DailyStats> {
  const { data } = await api.get<DailyStats>('/pomodoro-statistics/daily', { params: { date } })
  return data
}

export async function getSessions(): Promise<PomodoroSession[]> {
  const { data } = await api.get<PomodoroSession[]>('/pomodoro-sessions')
  return data
}

export async function createSession(payload: {
  taskId: string | null
  plannedWorkSeconds: number
  plannedBreakSeconds: number
}): Promise<PomodoroSession> {
  const { data } = await api.post<PomodoroSession>('/pomodoro-sessions', payload)
  return data
}

export async function updateSession(
  id: string,
  payload: { actualWorkSeconds: number; actualBreakSeconds: number },
): Promise<PomodoroSession> {
  const { data } = await api.put<PomodoroSession>(`/pomodoro-sessions/${id}`, payload)
  return data
}

export async function pauseSession(id: string): Promise<PomodoroSession> {
  const { data } = await api.post<PomodoroSession>(`/pomodoro-sessions/${id}/pause`)
  return data
}

export async function resumeSession(id: string): Promise<PomodoroSession> {
  const { data } = await api.post<PomodoroSession>(`/pomodoro-sessions/${id}/resume`)
  return data
}

export async function completeSession(id: string): Promise<PomodoroSession> {
  const { data } = await api.post<PomodoroSession>(`/pomodoro-sessions/${id}/complete`)
  return data
}

export async function cancelSession(id: string): Promise<PomodoroSession> {
  const { data } = await api.post<PomodoroSession>(`/pomodoro-sessions/${id}/cancel`)
  return data
}

export interface WeeklyStats {
  startDate: string
  endDate: string
  completedSessions: number
  totalWorkSeconds: number
  totalBreakSeconds: number
  dailyStatistics: DailyStats[]
}

export interface TaskStats {
  taskId: string
  taskTitle: string
  completedSessions: number
  totalWorkSeconds: number
}

export async function getWeeklyStats(startDate: string): Promise<WeeklyStats> {
  const { data } = await api.get<WeeklyStats>('/pomodoro-statistics/weekly', { params: { startDate } })
  return data
}

export async function getTaskStats(startDate: string, endDate: string): Promise<TaskStats[]> {
  const { data } = await api.get<TaskStats[]>('/pomodoro-statistics/by-task', {
    params: { startDate, endDate },
  })
  return data
}