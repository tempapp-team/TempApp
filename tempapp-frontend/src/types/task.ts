export interface Task {
    id: string; parentTaskId: string | null; title: string; description: string | null;
    status: TaskStatus; priority: TaskPriority; important: boolean; urgent: boolean;
    dueAt: string | null; estimatedDurationMinutes: number | null;
    recurrenceRule: RecurrenceRule | null; completedAt: string | null;
    createdAt: string; updatedAt: string; recurrenceGroupId: string | null;
  }
  export interface TaskCreateRequest {
    title: string; description?: string; priority?: TaskPriority;
    important?: boolean; urgent?: boolean; dueAt?: string | null;
    estimatedDurationMinutes?: number | null; recurrenceRule?: RecurrenceRule | null;
    parentTaskId?: string | null;
  }
  export interface TaskUpdateRequest {
    title: string; description?: string | null; status?: TaskStatus; priority?: TaskPriority;
    important: boolean; urgent: boolean; dueAt?: string | null;
    estimatedDurationMinutes?: number | null; recurrenceRule?: RecurrenceRule | null;
  }
  export interface TaskListParams { status?: TaskStatus; priority?: TaskPriority; sortBy?: string; direction?: 'asc' | 'desc' }
  