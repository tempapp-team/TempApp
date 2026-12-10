import type { CalendarEvent, RecurrenceRule } from '../types'
import { api } from './client'

export interface EventPayload {
  title: string
  description: string | null
  location: string | null
  color: string | null
  startAt: string
  endAt: string
  recurrenceRule: RecurrenceRule | null
}

export async function getEvents(): Promise<CalendarEvent[]> {
  const { data } = await api.get<CalendarEvent[]>('/events')
  return data
}

export async function getEventsBetween(start: string, end: string): Promise<CalendarEvent[]> {
  const { data } = await api.get<CalendarEvent[]>('/events/between', { params: { start, end } })
  return data
}

export async function createEvent(payload: EventPayload): Promise<CalendarEvent> {
  const { data } = await api.post<CalendarEvent>('/events', payload)
  return data
}

export async function updateEvent(id: string, payload: EventPayload): Promise<CalendarEvent> {
  const { data } = await api.put<CalendarEvent>(`/events/${id}`, payload)
  return data
}

export async function deleteEvent(id: string): Promise<void> {
  await api.delete(`/events/${id}`)
}