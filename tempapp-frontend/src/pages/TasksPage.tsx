import { useQueries, useQuery } from '@tanstack/react-query'
import { useEffect, useState } from 'react'
import { useSearchParams } from 'react-router-dom'
import { getTags, getTaskTags } from '../api/tags'
import { getTasks } from '../api/tasks'
import { EisenhowerMatrix } from '../components/EisenhowerMatrix'
import { KanbanBoard } from '../components/KanbanBoard'
import { TaskFormModal } from '../components/TaskFormModal'
import { TaskRow } from '../components/TaskRow'
import { useTaskMutations } from '../hooks/useTaskMutations'
import type { Task, TaskPriority, TaskStatus } from '../types'
import { getErrorMessage } from '../utils/errors'
import { taskPriorityLabels, taskStatusLabels } from '../utils/labels'
import { toUpdateRequest } from '../utils/tasks'

type View = 'list' | 'kanban' | 'matrix'
type ModalState =
  | { mode: 'create'; parent?: Task }
  | { mode: 'edit'; task: Task }
  | null

const viewLabels: Record<View, string> = {
  list: 'Список',
  kanban: 'Kanban',
  matrix: 'Матрица Эйзенхауэра',
}

function countDescendants(id: string, map: Map<string, Task[]>): number {
  const children = map.get(id) ?? []
  return children.reduce((sum, c) => sum + 1 + countDescendants(c.id, map), 0)
}

export default function TasksPage() {
  const [searchParams, setSearchParams] = useSearchParams()
  const [modal, setModal] = useState<ModalState>(() =>
    searchParams.get('new') === '1' ? { mode: 'create' } : null,
  )
  const [status, setStatus] = useState<TaskStatus | ''>('')
  const [priority, setPriority] = useState<TaskPriority | ''>('')
  const [tagFilter, setTagFilter] = useState('')
  const [sortBy, setSortBy] = useState('createdAt')
  const [direction, setDirection] = useState<'asc' | 'desc'>('desc')
  const [search, setSearch] = useState('')
  const [actionError, setActionError] = useState<string | null>(null)

  const rawView = searchParams.get('view')
  const view: View = rawView === 'kanban' || rawView === 'matrix' ? rawView : 'list'

  const setView = (next: View) =>
    setSearchParams(
      (prev) => {
        const p = new URLSearchParams(prev)
        p.set('view', next)
        return p
      },
      { replace: true },
    )

  useEffect(() => {
    if (searchParams.has('new')) {
      setSearchParams(
        (prev) => {
          const p = new URLSearchParams(prev)
          p.delete('new')
          return p
        },
        { replace: true },
      )
    }
  }, [searchParams, setSearchParams])

  const { update, remove } = useTaskMutations()

  const params = {
    status: view === 'list' ? status || undefined : undefined,
    priority: priority || undefined,
    sortBy,
    direction,
  }
  const tasksQ = useQuery({
    queryKey: ['tasks', params],
    queryFn: () => getTasks(params),
  })
  const tagsQ = useQuery({ queryKey: ['tags'], queryFn: getTags })

  const allTasks = tasksQ.data ?? []

  // Теги задач грузятся только когда выбран фильтр по тегу
  const tagQueries = useQueries({
    queries: tagFilter
      ? allTasks.map((t) => ({
          queryKey: ['task-tags', t.id],
          queryFn: () => getTaskTags(t.id),
          staleTime: 60_000,
        }))
      : [],
  })
  const tagFilterLoading = Boolean(tagFilter) && tagQueries.some((q) => q.isLoading)
  const taggedIds = tagFilter
    ? new Set(
        allTasks
          .filter((_, i) => tagQueries[i]?.data?.some((tag) => tag.id === tagFilter))
          .map((t) => t.id),
      )
    : null

  const query = search.trim().toLowerCase()
  const filtered = allTasks.filter(
    (t) =>
      (!taggedIds || taggedIds.has(t.id)) &&
      (!query ||
        t.title.toLowerCase().includes(query) ||
        (t.description ?? '').toLowerCase().includes(query)),
  )

  const visibleIds = new Set(filtered.map((t) => t.id))
  const childrenByParent = new Map<string, Task[]>()
  const roots: Task[] = []
  for (const t of filtered) {
    if (t.parentTaskId && visibleIds.has(t.parentTaskId)) {
      childrenByParent.set(t.parentTaskId, [...(childrenByParent.get(t.parentTaskId) ?? []), t])
    } else {
      roots.push(t)
    }
  }

  const run = async (action: () => Promise<unknown>) => {
    setActionError(null)
    try {
      await action()
    } catch (error) {
      setActionError(getErrorMessage(error))
    }
  }

  const handleStatusChange = (task: Task, newStatus: TaskStatus) =>
    run(() => update.mutateAsync({ id: task.id, payload: toUpdateRequest(task, { status: newStatus }) }))

  const handleFlagsChange = (task: Task, flags: { important: boolean; urgent: boolean }) =>
    run(() => update.mutateAsync({ id: task.id, payload: toUpdateRequest(task, flags) }))

  const handleDelete = (task: Task) => {
    const sub = countDescendants(task.id, childrenByParent)
    const extra = sub > 0 ? `\n\nВместе с ней будут удалены подзадачи: ${sub}.` : ''
    if (!window.confirm(`Удалить задачу «${task.title}»?${extra}`)) return
    return run(() => remove.mutateAsync(task.id))
  }

  const openEdit = (task: Task) => setModal({ mode: 'edit', task })

  return (
    <div className="page">
      <div className="page-header">
        <h1>Задачи</h1>
        <button className="btn" onClick={() => setModal({ mode: 'create' })}>
          + Новая задача
        </button>
      </div>

      <div className="segmented">
        {(Object.keys(viewLabels) as View[]).map((v) => (
          <button
            key={v}
            className={v === view ? 'segmented-btn active' : 'segmented-btn'}
            onClick={() => setView(v)}
          >
            {viewLabels[v]}
          </button>
        ))}
      </div>

      <div className="toolbar">
        <input
          type="search"
          placeholder="Поиск по названию и описанию"
          value={search}
          onChange={(e) => setSearch(e.target.value)}
        />
        {view === 'list' && (
          <select value={status} onChange={(e) => setStatus(e.target.value as TaskStatus | '')}>
            <option value="">Все статусы</option>
            {Object.entries(taskStatusLabels).map(([value, label]) => (
              <option key={value} value={value}>{label}</option>
            ))}
          </select>
        )}
        <select value={priority} onChange={(e) => setPriority(e.target.value as TaskPriority | '')}>
          <option value="">Все приоритеты</option>
          {Object.entries(taskPriorityLabels).map(([value, label]) => (
            <option key={value} value={value}>{label}</option>
          ))}
        </select>
        <select value={tagFilter} onChange={(e) => setTagFilter(e.target.value)}>
          <option value="">Все теги</option>
          {(tagsQ.data ?? []).map((tag) => (
            <option key={tag.id} value={tag.id}>#{tag.name}</option>
          ))}
        </select>
        <select value={sortBy} onChange={(e) => setSortBy(e.target.value)}>
          <option value="createdAt">По дате создания</option>
          <option value="dueAt">По сроку</option>
          <option value="priority">По приоритету</option>
        </select>
        <select value={direction} onChange={(e) => setDirection(e.target.value as 'asc' | 'desc')}>
          <option value="asc">По возрастанию</option>
          <option value="desc">По убыванию</option>
        </select>
      </div>

      {tasksQ.isError && <p className="form-error">{getErrorMessage(tasksQ.error)}</p>}
      {actionError && <p className="form-error">{actionError}</p>}

      {tasksQ.isLoading || tagFilterLoading ? (
        <p className="muted">Загрузка…</p>
      ) : view === 'kanban' ? (
        <KanbanBoard tasks={filtered} onMove={handleStatusChange} onEdit={openEdit} />
      ) : view === 'matrix' ? (
        <EisenhowerMatrix tasks={filtered} onMove={handleFlagsChange} onEdit={openEdit} />
      ) : (
        <section className="panel">
          {filtered.length === 0 ? (
            <p className="muted">Задач не найдено.</p>
          ) : (
            <div className="task-list">
              {roots.map((task) => (
                <TaskRow
                  key={task.id}
                  task={task}
                  childrenByParent={childrenByParent}
                  onStatusChange={handleStatusChange}
                  onEdit={openEdit}
                  onAddSubtask={(t) => setModal({ mode: 'create', parent: t })}
                  onDelete={handleDelete}
                />
              ))}
            </div>
          )}
        </section>
      )}

      {modal && (
        <TaskFormModal
          mode={modal.mode}
          task={modal.mode === 'edit' ? modal.task : undefined}
          parentTask={modal.mode === 'create' ? modal.parent : undefined}
          onClose={() => setModal(null)}
        />
      )}
    </div>
  )
}