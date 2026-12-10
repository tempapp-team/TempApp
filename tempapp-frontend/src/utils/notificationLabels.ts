export const notificationTypeLabels: Record<string, string> = {
    NEW_TASK: 'Новая задача',
    TASK_COMPLETED: 'Задача выполнена',
    REST_REMINDER: 'Время отдохнуть',
    DEADLINE_24H: 'Дедлайн через 24 часа',
    DEADLINE_1H: 'Дедлайн через 1 час',
    DEADLINE_15M: 'Дедлайн через 15 минут',
  }
  
  export const notificationChannelLabels: Record<string, string> = {
    TELEGRAM: 'Telegram',
  }
  
  export const notificationStatusLabels: Record<string, string> = {
    PENDING: 'Ожидает',
    FAILED: 'Ошибка',
    CANCELLED: 'Отменено',
  }
  
  export function labelFor(map: Record<string, string>, value: string): string {
    return map[value] ?? value
  }