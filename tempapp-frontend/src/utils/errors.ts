import { isAxiosError } from 'axios'

function fromBody(data: unknown): string | null {
  if (typeof data === 'string' && data.length < 200) return data
  if (typeof data !== 'object' || data === null) return null
  const body = data as Record<string, unknown>

  for (const key of ['errors', 'fieldErrors', 'details']) {
    const value = body[key]
    if (Array.isArray(value)) {
      const parts = value
        .map((item) =>
          typeof item === 'string'
            ? item
            : typeof item === 'object' && item !== null && 'message' in item
              ? String((item as { message: unknown }).message)
              : null,
        )
        .filter(Boolean)
      if (parts.length) return parts.join('. ')
    } else if (typeof value === 'object' && value !== null) {
      const parts = Object.values(value).map(String)
      if (parts.length) return parts.join('. ')
    }
  }

  if (typeof body.message === 'string' && body.message.trim()) return body.message
  return null
}

export function getErrorMessage(error: unknown): string {
  if (isAxiosError(error)) {
    if (!error.response) {
      return 'Не удалось связаться с сервером. Проверьте, что бэкенд запущен.'
    }

    const { status, data } = error.response

    const message = fromBody(data)
    if (message) return message

    switch (status) {
      case 400:
        return 'Проверьте правильность введённых данных.'
      case 401:
        return 'Сессия истекла. Войдите снова.'
      case 403:
        return 'У вас нет доступа к этому действию.'
      case 404:
        return 'Запрошенный объект не найден.'
      case 409:
        return 'Такие данные уже существуют или конфликтуют с текущими.'
      default:
        return 'Внутренняя ошибка сервера. Попробуйте позже.'
    }
  }
  return 'Произошла непредвиденная ошибка.'
}

// Ошибки валидации по полям: { "title": "Название задачи обязательно" }
export function getFieldErrors(error: unknown): Record<string, string> {
  if (!isAxiosError(error)) return {}
  const errors = (error.response?.data as { errors?: unknown } | undefined)?.errors
  if (errors && typeof errors === 'object' && !Array.isArray(errors)) {
    return errors as Record<string, string>
  }
  return {}
}