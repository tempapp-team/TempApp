import { useQuery, useQueryClient } from '@tanstack/react-query'
import { useState } from 'react'
import { createTag, deleteTag, getTags, updateTag } from '../api/tags'
import { InlineEdit } from '../components/InlineEdit'
import { getErrorMessage } from '../utils/errors'

export default function TagsPage() {
  const queryClient = useQueryClient()
  const [name, setName] = useState('')
  const [error, setError] = useState<string | null>(null)

  const tagsQ = useQuery({ queryKey: ['tags'], queryFn: getTags })
  const tags = [...(tagsQ.data ?? [])].sort((a, b) => a.name.localeCompare(b.name, 'ru'))

  const run = async (action: () => Promise<unknown>) => {
    setError(null)
    try {
      await action()
      await Promise.all([
        queryClient.invalidateQueries({ queryKey: ['tags'] }),
        queryClient.invalidateQueries({ queryKey: ['task-tags'] }),
      ])
    } catch (e) {
      setError(getErrorMessage(e))
    }
  }

  const add = () => {
    const value = name.trim()
    if (!value) return
    void run(async () => {
      await createTag({ name: value })
      setName('')
    })
  }

  return (
    <div className="page">
      <div className="page-header">
        <h1>Теги</h1>
      </div>

      <section className="panel">
        <div className="add-row">
          <input
            type="text"
            placeholder="Название нового тега"
            value={name}
            onChange={(e) => setName(e.target.value)}
            onKeyDown={(e) => e.key === 'Enter' && add()}
          />
          <button className="btn" onClick={add}>
            Создать
          </button>
        </div>

        {error && <p className="form-error">{error}</p>}
        {tagsQ.isError && <p className="form-error">{getErrorMessage(tagsQ.error)}</p>}

        {tagsQ.isLoading ? (
          <p className="muted">Загрузка…</p>
        ) : tags.length === 0 ? (
          <p className="muted">Тегов пока нет.</p>
        ) : (
          <ul className="list tags-manage">
            {tags.map((tag) => (
              <li key={tag.id}>
                <InlineEdit
                  value={tag.name}
                  maxLength={100}
                  onSave={(newName) => void run(() => updateTag(tag.id, { name: newName }))}
                />
                <button
                  className="btn btn-danger btn-small"
                  onClick={() => {
                    if (window.confirm(`Удалить тег «${tag.name}»? Он будет снят со всех задач.`)) {
                      void run(() => deleteTag(tag.id))
                    }
                  }}
                >
                  Удалить
                </button>
              </li>
            ))}
          </ul>
        )}
      </section>
    </div>
  )
}