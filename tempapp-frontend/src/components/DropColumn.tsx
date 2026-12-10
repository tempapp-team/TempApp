import { useState, type DragEvent, type ReactNode } from 'react'
import { TASK_DRAG_TYPE } from '../utils/dnd'

interface Props {
  title: string
  hint?: string
  count: number
  className?: string
  onDropTask: (taskId: string) => void
  children: ReactNode
}

export function DropColumn({ title, hint, count, className = '', onDropTask, children }: Props) {
  const [isOver, setIsOver] = useState(false)

  const handleDrop = (e: DragEvent<HTMLElement>) => {
    e.preventDefault()
    setIsOver(false)
    const taskId = e.dataTransfer.getData(TASK_DRAG_TYPE)
    if (taskId) onDropTask(taskId)
  }

  return (
    <section
      className={`drop-col ${className}${isOver ? ' drop-over' : ''}`}
      onDragOver={(e) => {
        e.preventDefault()
        setIsOver(true)
      }}
      onDragLeave={(e) => {
        if (!e.currentTarget.contains(e.relatedTarget as Node | null)) setIsOver(false)
      }}
      onDrop={handleDrop}
    >
      <header className="drop-col-header">
        <div>
          <strong>{title}</strong>
          {hint && <div className="muted drop-hint">{hint}</div>}
        </div>
        <span className="badge">{count}</span>
      </header>
      <div className="drop-body">{children}</div>
    </section>
  )
}