import { zodResolver } from '@hookform/resolvers/zod'
import { useQuery, useQueryClient } from '@tanstack/react-query'
import { useState } from 'react'
import { useForm } from 'react-hook-form'
import { z } from 'zod'
import { addTagToTask, getTaskTags, removeTagFromTask } from '../api/tags'
import { useTaskMutations } from '../hooks/useTaskMutations'
import type { Task } from '../types'
import { fromDateTimeLocalValue, toDateTimeLocalValue } from '../utils/dates'
import { getErrorMessage, getFieldErrors } from '../utils/errors'
import { taskPriorityLabels, taskStatusLabels } from '../utils/labels'
import { ChecklistSection } from './ChecklistSection'
import { TagPicker } from './TagPicker'

const schema = z
  .object({
    title: z.string().trim().min(1, 'Введите название').max(255, 'Не более 255 символов'),
    description: z.string(),
    status: z.enum(['NEW', 'IN_PROGRESS', 'COMPLETED', 'CANCELLED']),
    priority: z.enum(['LOW', 'MEDIUM', 'HIGH']),
    important: z.boolean(),
    urgent: z.boolean(),
    dueAt: z.string(),
    estimatedDurationMinutes: z
      .string()
      .refine((v) => v === '' || (/^\d+$/.test(v) && Number(v) > 0), 'Введите целое число больше нуля'),
    recurrenceRule: z.enum(['', 'DAILY', 'WEEKLY', 'MONTHLY']),
  })
  .refine((v) => v.recurrenceRule === '' || v.dueAt !== '', {
    message: 'Для повторения укажите срок',
    path: ['dueAt'],
  })

type FormValues = z.infer<typeof schema>

interface Props {
  mode: 'create' | 'edit'
  task?: Task
  parentTask?: Task
  onClose: () => void
}

// Возвращает число неудавшихся операций
async function syncTags(taskId: string, original: string[], selected: string[]): Promise<number> {
  const toAdd = selected.filter((id) => !original.includes(id))
  const toRemove = original.filter((id) => !selected.includes(id))
  const results = await Promise.allSettled([
    ...toAdd.map((id) => addTagToTask(taskId, id)),
    ...toRemove.map((id) => removeTagFromTask(taskId, id)),
  ])
  return results.filter((r) => r.status === 'rejected').length
}

export function TaskFormModal({ mode, task, parentTask, onClose }: Props) {
  const queryClient = useQueryClient()
  const { create, update } = useTaskMutations()
  const [serverError, setServerError] = useState<string | null>(null)
  const [pickedTagIds, setPickedTagIds] = useState<string[] | null>(null)

  const taskTagsQ = useQuery({
    queryKey: ['task-tags', task?.id],
    queryFn: () => getTaskTags(task!.id),
    enabled: mode === 'edit' && Boolean(task),
  })
  const originalTagIds = taskTagsQ.data?.map((t) => t.id) ?? []
  const selectedTagIds = pickedTagIds ?? originalTagIds
  const tagsLoading = mode === 'edit' && taskTagsQ.isLoading

  const {
    register,
    handleSubmit,
    setError,
    formState: { errors, isSubmitting },
  } = useForm<FormValues>({
    resolver: zodResolver(schema),
    defaultValues: {
      title: task?.title ?? '',
      description: task?.description ?? '',
      status: task?.status ?? 'NEW',
      priority: task?.priority ?? 'MEDIUM',
      important: task?.important ?? false,
      urgent: task?.urgent ?? false,
      dueAt: toDateTimeLocalValue(task?.dueAt ?? null),
      estimatedDurationMinutes: task?.estimatedDurationMinutes?.toString() ?? '',
      recurrenceRule: task?.recurrenceRule ?? '',
    },
  })

  const onSubmit = async (v: FormValues) => {
    setServerError(null)
    const common = {
      title: v.title.trim(),
      description: v.description.trim() || null,
      priority: v.priority,
      important: v.important,
      urgent: v.urgent,
      dueAt: fromDateTimeLocalValue(v.dueAt),
      estimatedDurationMinutes: v.estimatedDurationMinutes ? Number(v.estimatedDurationMinutes) : null,
      recurrenceRule: v.recurrenceRule || null,
    }

    let saved: Task
    try {
      if (mode === 'edit' && task) {
        saved = await update.mutateAsync({ id: task.id, payload: { ...common, status: v.status } })
      } else {
        saved = await create.mutateAsync({ ...common, parentTaskId: parentTask?.id ?? null })
      }
    } catch (error) {
      let handled = false
      for (const [field, message] of Object.entries(getFieldErrors(error))) {
        if (field in schema.shape) {
          setError(field as keyof FormValues, { message })
          handled = true
        }
      }
      if (!handled) setServerError(getErrorMessage(error))
      return
    }

    const failed = await syncTags(saved.id, mode === 'edit' ? originalTagIds : [], selectedTagIds)
    await queryClient.invalidateQueries({ queryKey: ['task-tags'] })
    if (failed > 0) {
      window.alert(`Задача сохранена, но не удалось обновить теги: ${failed}.`)
    }
    onClose()
  }

  const title =
    mode === 'edit'
      ? 'Редактирование задачи'
      : parentTask
        ? `Новая подзадача для «${parentTask.title}»`
        : 'Новая задача'

  return (
    <div className="modal-overlay" onMouseDown={onClose}>
      <form
        className="modal form"
        onMouseDown={(e) => e.stopPropagation()}
        onSubmit={handleSubmit(onSubmit)}
        noValidate
      >
        <h2>{title}</h2>

        <label className="field">
          Название
          <input type="text" autoFocus {...register('title')} />
          {errors.title && <span className="field-error">{errors.title.message}</span>}
        </label>

        <label className="field">
          Описание
          <textarea rows={3} {...register('description')} />
        </label>

        <div className="field-row">
          {mode === 'edit' && (
            <label className="field">
              Статус
              <select {...register('status')}>
                {Object.entries(taskStatusLabels).map(([value, label]) => (
                  <option key={value} value={value}>{label}</option>
                ))}
              </select>
            </label>
          )}
          <label className="field">
            Приоритет
            <select {...register('priority')}>
              {Object.entries(taskPriorityLabels).map(([value, label]) => (
                <option key={value} value={value}>{label}</option>
              ))}
            </select>
          </label>
        </div>

        <div className="field-row">
          <label className="checkbox">
            <input type="checkbox" {...register('important')} /> Важная
          </label>
          <label className="checkbox">
            <input type="checkbox" {...register('urgent')} /> Срочная
          </label>
        </div>

        <div className="field-row">
          <label className="field">
            Срок
            <input type="datetime-local" {...register('dueAt')} />
            {errors.dueAt && <span className="field-error">{errors.dueAt.message}</span>}
          </label>
          <label className="field">
            Оценка, минут
            <input type="text" inputMode="numeric" {...register('estimatedDurationMinutes')} />
            {errors.estimatedDurationMinutes && (
              <span className="field-error">{errors.estimatedDurationMinutes.message}</span>
            )}
          </label>
        </div>

        <label className="field">
          Повторение
          <select {...register('recurrenceRule')}>
            <option value="">Не повторять</option>
            <option value="DAILY">Каждый день</option>
            <option value="WEEKLY">Каждую неделю</option>
            <option value="MONTHLY">Каждый месяц</option>
          </select>
          {errors.recurrenceRule && <span className="field-error">{errors.recurrenceRule.message}</span>}
        </label>

        <TagPicker selectedIds={selectedTagIds} onChange={setPickedTagIds} />

        {mode === 'edit' && task ? (
          <ChecklistSection taskId={task.id} />
        ) : (
          <p className="muted">Чек-листы можно добавить после сохранения задачи.</p>
        )}

        {serverError && <p className="form-error">{serverError}</p>}

        <div className="modal-actions">
          <button type="button" className="btn btn-secondary" onClick={onClose}>
            Отмена
          </button>
          <button type="submit" className="btn" disabled={isSubmitting || tagsLoading}>
            {isSubmitting ? 'Сохраняем…' : 'Сохранить'}
          </button>
        </div>
      </form>
    </div>
  )
}