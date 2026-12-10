export interface CalendarEvent {
    id: string; title: string; description: string | null; location: string | null;
    color: string | null; startAt: string; endAt: string; recurrenceRule: string | null;
    createdAt: string; updatedAt: string;
  }
  export type EventRequest = Omit<CalendarEvent, 'id' | 'createdAt' | 'updatedAt'>;
  