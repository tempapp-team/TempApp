export interface PomodoroSession {
    id: string; taskId: string | null; status: PomodoroStatus;
    startedAt: string; pausedAt: string | null; endedAt: string | null;
    plannedWorkSeconds: number; plannedBreakSeconds: number;
    actualWorkSeconds: number | null; actualBreakSeconds: number | null;
    savePartialResult: boolean; createdAt: string;
  }
  export interface PomodoroCreateRequest {
    taskId?: string | null; plannedWorkSeconds?: number; plannedBreakSeconds?: number; savePartialResult?: boolean;
  }
  export interface DailyStats { date: string; completedSessions: number; totalWorkSeconds: number; totalBreakSeconds: number }
  export interface WeeklyStats {
    startDate: string; endDate: string; completedSessions: number;
    totalWorkSeconds: number; totalBreakSeconds: number; dailyStatistics: DailyStats[];
  }
  export interface TaskStats { taskId: string; taskTitle: string; completedSessions: number; totalWorkSeconds: number }
  