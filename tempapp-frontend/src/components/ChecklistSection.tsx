import { useQuery, useQueryClient } from '@tanstack/react-query'
import { useState } from 'react'
import {
    createChecklist,
    createChecklistItem,
    deleteChecklist,
    deleteChecklistItem,
    getChecklistItems,
    getChecklists,
    updateChecklist,
    updateChecklistItem,
    type Checklist,
    type ChecklistItem,
} from '../api/checklists'
import { getErrorMessage } from '../utils/errors'
import { InlineEdit } from './InlineEdit'

const nextPosition = (list: { position: number | null }[]) =>
  list.reduce((max, x) => Math.max(max, x.position ?? 0), -1) + 1

function ChecklistBlock({ checklist, taskId }: { checklist: Checklist; taskId: string }) {
  const queryClient = useQueryClient()
  const [newItem, setNewItem] = useState('')
  const [error, setError] = useState<string | null>(null)

  const itemsQ = useQuery({
    queryKey: ['checklist-items', checklist.id],
    queryFn: () => getChecklistItems(checklist.id),
  })
  const items: ChecklistItem[] = itemsQ.data ?? []
  const done = items.filter((i) => i.completed).length
  const percent = items.length ? Math.round((done / items.length) * 100) : 0

  const run = async (action: () => Promise<unknown>) => {
    setError(null)
    try {
      await action()
      await Promise.all([
        queryClient.invalidateQueries({ queryKey: ['checklist-items', checklist.id] }),
        queryClient.invalidateQueries({ queryKey: ['checklists', taskId] }),
      ])
    } catch (e) {
      setError(getErrorMessage(e))
    }
  }

  const addItem = () => {
    const content = newItem.trim()
    if (!content) return
    void run(async () => {
      await createChecklistItem(checklist.id, { content, position: nextPosition(items) })
      setNewItem('')
    })
  }

  return (
    <div className="checklist">
      <div className="checklist-header">
        <InlineEdit
          className="checklist-title"
          value={checklist.title}
          maxLength={255}
          onSave={(title) => void run(() => updateChecklist(checklist.id, { title }))}
        />
        <button
          type="button"
          className="btn btn-danger btn-small"
          onClick={() => {
            if (window.confirm(`Удалить чек-лист «${checklist.title}» со всеми пунктами?`)) {
              void run(() => deleteChecklist(checklist.id))
            }
          }}
        >
          Удалить
        </button>
      </div>

      {items.length > 0 && (
        <div className="progress-row">
          <div className="progress">
            <div className="progress-bar" style={{ width: `${percent}%` }} />
          </div>
          <span className="muted">
            {done}/{items.length}
          </span>
        </div>
      )}

      <ul className="checklist-items">
        {items.map((item) => (
          <li key={item.id} className={item.completed ? 'item-done' : ''}>
            <input
              type="checkbox"
              checked={item.completed}
              onChange={() =>
                void run(() =>
                  updateChecklistItem(checklist.id, item.id, {
                    content: item.content,
                    completed: !item.completed,
                  }),
                )
              }
            />
            <InlineEdit
              className="item-text"
              value={item.content}
              maxLength={500}
              onSave={(content) =>
                void run(() =>
                  updateChecklistItem(checklist.id, item.id, { content, completed: item.completed }),
                )
              }
            />
            <button
              type="button"
              className="icon-btn"
              aria-label="Удалить пункт"
              onClick={() => void run(() => deleteChecklistItem(checklist.id, item.id))}
            >
              ×
            </button>
          </li>
        ))}
      </ul>

      <div className="add-row">
        <input
          type="text"
          placeholder="Новый пункт"
          maxLength={500}
          value={newItem}
          onChange={(e) => setNewItem(e.target.value)}
          onKeyDown={(e) => {
            if (e.key === 'Enter') {
              e.preventDefault()
              addItem()
            }
          }}
        />
        <button type="button" className="btn btn-secondary btn-small" onClick={addItem}>
          Добавить
        </button>
      </div>

      {error && <p className="form-error">{error}</p>}
    </div>
  )
}

export function ChecklistSection({ taskId }: { taskId: string }) {
  const queryClient = useQueryClient()
  const [title, setTitle] = useState('')
  const [error, setError] = useState<string | null>(null)

  const listsQ = useQuery({
    queryKey: ['checklists', taskId],
    queryFn: () => getChecklists(taskId),
  })

  const lists = [...(listsQ.data ?? [])].sort(
    (a, b) => (a.position ?? 0) - (b.position ?? 0) || a.createdAt.localeCompare(b.createdAt),
  )

  const addList = async () => {
    const value = title.trim()
    if (!value) return
    setError(null)
    try {
      await createChecklist(taskId, { title: value, position: nextPosition(lists) })
      setTitle('')
      await queryClient.invalidateQueries({ queryKey: ['checklists', taskId] })
    } catch (e) {
      setError(getErrorMessage(e))
    }
  }

  return (
    <div className="checklists">
      <h3>Чек-листы</h3>

      {listsQ.isLoading && <p className="muted">Загрузка…</p>}
      {listsQ.isError && <p className="form-error">{getErrorMessage(listsQ.error)}</p>}

      {lists.map((list) => (
        <ChecklistBlock key={list.id} checklist={list} taskId={taskId} />
      ))}

      <div className="add-row">
        <input
          type="text"
          placeholder="Новый чек-лист"
          maxLength={255}
          value={title}
          onChange={(e) => setTitle(e.target.value)}
          onKeyDown={(e) => {
            if (e.key === 'Enter') {
              e.preventDefault()
              void addList()
            }
          }}
        />
        <button type="button" className="btn btn-secondary btn-small" onClick={() => void addList()}>
          Создать
        </button>
      </div>

      {error && <p className="form-error">{error}</p>}
    </div>
  )
}