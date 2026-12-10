export type TaskStatus = 'NEW' | 'IN_PROGRESS' | 'COMPLETED' | 'CANCELLED';
export type TaskPriority = 'LOW' | 'MEDIUM' | 'HIGH';
export type RecurrenceRule = 'DAILY' | 'WEEKLY' | 'MONTHLY';
export type PomodoroStatus = 'RUNNING' | 'PAUSED' | 'COMPLETED' | 'CANCELLED';
export type NotificationStatus = 'PENDING' | 'SENT' | 'FAILED' | 'CANCELLED';
export type NotificationChannel = 'TELEGRAM' | 'PUSH';