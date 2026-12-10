import { useRef, useState } from 'react'

interface Props {
  value: string
  maxLength: number
  onSave: (value: string) => void
  className?: string
}

export function InlineEdit({ value, maxLength, onSave, className = '' }: Props) {
  const [editing, setEditing] = useState(false)
  const [draft, setDraft] = useState(value)
  const skipCommit = useRef(false)

  const commit = () => {
    if (skipCommit.current) {
      skipCommit.current = false
      return
    }
    setEditing(false)
    const text = draft.trim()
    if (text && text !== value) onSave(text)
  }

  if (!editing) {
    return (
      <span
        className={`inline-edit ${className}`}
        title="Нажмите, чтобы изменить"
        onClick={() => {
          setDraft(value)
          setEditing(true)
        }}
      >
        {value}
      </span>
    )
  }

  return (
    <input
      className="inline-edit-input"
      autoFocus
      value={draft}
      maxLength={maxLength}
      onChange={(e) => setDraft(e.target.value)}
      onBlur={commit}
      onKeyDown={(e) => {
        if (e.key === 'Enter') {
          e.preventDefault()
          commit()
        } else if (e.key === 'Escape') {
          e.preventDefault()
          e.stopPropagation()
          skipCommit.current = true
          setEditing(false)
        }
      }}
    />
  )
}