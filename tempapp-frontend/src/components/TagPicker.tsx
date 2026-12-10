import { useQuery, useQueryClient } from '@tanstack/react-query'
import { useState } from 'react'
import { createTag, getTags } from '../api/tags'
import { getErrorMessage } from '../utils/errors'

interface Props {
  selectedIds: string[]
  onChange: (ids: string[]) => void
}

export function TagPicker({ selectedIds, onChange }: Props) {
  const queryClient = useQueryClient()
  const [newName, setNewName] = useState('')
  const [error, setError] = useState<string | null>(null)

  const tagsQ = useQuery({ queryKey: ['tags'], queryFn: getTags })
  const tags = [...(tagsQ.data ?? [])].sort((a, b) => a.name.localeCompare(b.name, 'ru'))

  const toggle = (id: string) =>
    onChange(selectedIds.includes(id) ? selectedIds.filter((x) => x !== id) : [...selectedIds, id])

  const addNew = async () => {
    const name = newName.trim()
    if (!name) return
    setError(null)
    try {
      const tag = await createTag({ name })
      await queryClient.invalidateQueries({ queryKey: ['tags'] })
      setNewName('')
      onChange([...selectedIds, tag.id])
    } catch (e) {
      setError(getErrorMessage(e))
    }
  }

  return (
    <div className="field">
      Теги
      <div className="tag-list">
        {tagsQ.isLoading && <span className="muted">Загрузка…</span>}
        {!tagsQ.isLoading && tags.length === 0 && <span className="muted">Тегов пока нет.</span>}
        {tags.map((tag) => (
          <button
            key={tag.id}
            type="button"
            className={selectedIds.includes(tag.id) ? 'tag-chip active' : 'tag-chip'}
            onClick={() => toggle(tag.id)}
          >
            #{tag.name}
          </button>
        ))}
      </div>
      <div className="add-row">
        <input
          type="text"
          placeholder="Новый тег"
          value={newName}
          onChange={(e) => setNewName(e.target.value)}
          onKeyDown={(e) => {
            if (e.key === 'Enter') {
              e.preventDefault()
              void addNew()
            }
          }}
        />
        <button type="button" className="btn btn-secondary btn-small" onClick={() => void addNew()}>
          Создать
        </button>
      </div>
      {error && <span className="field-error">{error}</span>}
    </div>
  )
}