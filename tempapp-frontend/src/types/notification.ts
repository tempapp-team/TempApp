export interface AppNotification {
    id: string; taskId: string | null; eventId: string | null; type: string;
    channel: NotificationChannel; status: NotificationStatus;
    scheduledAt: string | null; sentAt: string | null; errorMessage: string | null; createdAt: string;
  }
  export interface NotificationSettings {
    notifyNewTasks: boolean; notifyDeadlines: boolean; notifyCompletedTasks: boolean;
    notifyRescheduledTasks: boolean; notifyEvents: boolean; notifyRest: boolean;
    deadline24h: boolean; deadline1h: boolean; deadline15m: boolean;
    quietHoursStart: string | null; quietHoursEnd: string | null;
    maxNotificationsPerDay: number | null; use24HourFormat: boolean;
  }