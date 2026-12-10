import { useQuery } from '@tanstack/react-query'
import { getTaskTags } from '../api/tags'

export function TaskTags({ taskId }: { taskId: string }) {
  const tagsQ = useQuery({
    queryKey: ['task-tags', taskId],
    queryFn: () => getTaskTags(taskId),
    staleTime: 60_000,
  })

  if (!tagsQ.data?.length) return null
  return (
    <>
      {tagsQ.data.map((tag) => (
        <span key={tag.id} className="badge badge-tag">
          #{tag.name}
        </span>
      ))}
    </>
  )
}