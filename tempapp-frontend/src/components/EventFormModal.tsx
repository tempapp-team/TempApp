import { zodResolver } from '@hookform/resolvers/zod'
import { useState } from 'react'
import { useForm } from 'react-hook-form'
import { z } from 'zod'
import { useEventMutations } from '../hooks/useEventMutations'
import type { CalendarEvent } from '../types'
import { DEFAULT_EVENT_COLOR } from '../utils/calendar'
import { fromDateTimeLocalValue, toDateTimeLocalValue } from '../utils/dates'
import { getErrorMessage, getFieldErrors } from '../utils/errors'

const schema = z
  .object({
    title: z.string().trim().min(1, 'Введите название').max(255, 'Не более 255 символов'),
    description: z.string(),
    location: z.string().max(255, 'Не более 255 символов'),
    color: z.string().max(30),
    startAt: z.string().min(1, 'Укажите начало'),
    endAt: z.string().min(1, 'Укажите окончание'),
    recurrenceRule: z.enum(['', 'DAILY', 'WEEKLY', 'MONTHLY']),
  })
  .refine((v) => !v.startAt || !v.endAt || new Date(v.endAt) > new Date(v.startAt), {
    message: 'Окончание должно быть позже начала',
    path: ['endAt'],
  })

type FormValues = z.infer<typeof schema>

interface Props {
  event?: CalendarEvent
  defaultStart?: Date
  defaultEnd?: Date
  onClose: () => void
}

export function EventFormModal({ event, defaultStart, defaultEnd, onClose }: Props) {
  const { create, update, remove } = useEventMutations()
  const [serverError, setServerError] = useState<string | null>(null)

  const {
    register,
    handleSubmit,
    setError,
    formState: { errors, isSubmitting },
  } = useForm<FormValues>({
    resolver: zodResolver(schema),
    defaultValues: {
      title: event?.title ?? '',
      description: event?.description ?? '',
      location: event?.location ?? '',
      color: event?.color && /^#[0-9a-fA-F]{6}$/.test(event.color) ? event.color : DEFAULT_EVENT_COLOR,
      startAt: toDateTimeLocalValue(event?.startAt ?? defaultStart?.toISOString() ?? null),
      endAt: toDateTimeLocalValue(event?.endAt ?? defaultEnd?.toISOString() ?? null),
      recurrenceRule:
        event?.recurrenceRule === 'DAILY' ||
        event?.recurrenceRule === 'WEEKLY' ||
        event?.recurrenceRule === 'MONTHLY'
          ? event.recurrenceRule
          : '',
    },
  })

  const onSubmit = async (v: FormValues) => {
    setServerError(null)
    const payload = {
      title: v.title.trim(),
      description: v.description.trim() || null,
      location: v.location.trim() || null,
      color: v.color,
      startAt: fromDateTimeLocalValue(v.startAt)!,
      endAt: fromDateTimeLocalValue(v.endAt)!,
      recurrenceRule: v.recurrenceRule || null,
    }
    try {
      if (event) await update.mutateAsync({ id: event.id, payload })
      else await create.mutateAsync(payload)
      onClose()
    } catch (error) {
      let handled = false
      for (const [field, message] of Object.entries(getFieldErrors(error))) {
        if (field in schema.shape) {
          setError(field as keyof FormValues, { message })
          handled = true
        }
      }
      if (!handled) setServerError(getErrorMessage(error))
    }
  }

  const handleDelete = async () => {
    if (!event) return
    const extra = event.recurrenceRule ? '\n\nБудет удалена вся серия повторяющихся событий.' : ''
    if (!window.confirm(`Удалить событие «${event.title}»?${extra}`)) return
    try {
      await remove.mutateAsync(event.id)
      onClose()
    } catch (error) {
      setServerError(getErrorMessage(error))
    }
  }

  return (
    <div className="modal-overlay" onMouseDown={onClose}>
      <form
        className="modal form"
        onMouseDown={(e) => e.stopPropagation()}
        onSubmit={handleSubmit(onSubmit)}
        noValidate
      >
        <h2>{event ? 'Редактирование события' : 'Новое событие'}</h2>

        <label className="field">
          Название
          <input type="text" autoFocus {...register('title')} />
          {errors.title && <span className="field-error">{errors.title.message}</span>}
        </label>

        <div className="field-row">
          <label className="field">
            Начало
            <input type="datetime-local" {...register('startAt')} />
            {errors.startAt && <span className="field-error">{errors.startAt.message}</span>}
          </label>
          <label className="field">
            Окончание
            <input type="datetime-local" {...register('endAt')} />
            {errors.endAt && <span className="field-error">{errors.endAt.message}</span>}
          </label>
        </div>

        <label className="field">
          Место
          <input type="text" {...register('location')} />
          {errors.location && <span className="field-error">{errors.location.message}</span>}
        </label>

        <label className="field">
          Описание
          <textarea rows={3} {...register('description')} />
        </label>

        <div className="field-row">
          <label className="field">
            Повторение
            <select {...register('recurrenceRule')}>
              <option value="">Не повторять</option>
              <option value="DAILY">Каждый день</option>
              <option value="WEEKLY">Каждую неделю</option>
              <option value="MONTHLY">Каждый месяц</option>
            </select>
          </label>
          <label className="field field-color">
            Цвет
            <input type="color" {...register('color')} />
          </label>
        </div>

        {event?.recurrenceRule && (
          <p className="muted">Изменения затронут всю серию повторяющихся событий.</p>
        )}
        {serverError && <p className="form-error">{serverError}</p>}

        <div className="modal-actions">
          {event && (
            <button type="button" className="btn btn-danger" onClick={handleDelete}>
              Удалить
            </button>
          )}
          <span className="spacer" />
          <button type="button" className="btn btn-secondary" onClick={onClose}>
            Отмена
          </button>
          <button type="submit" className="btn" disabled={isSubmitting}>
            {isSubmitting ? 'Сохраняем…' : 'Сохранить'}
          </button>
        </div>
      </form>
    </div>
  )
}