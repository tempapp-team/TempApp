import { useMutation, useQueryClient } from '@tanstack/react-query'
import { createTask, deleteTask, updateTask, type TaskUpdateRequest } from '../api/tasks'

export function useTaskMutations() {
  const queryClient = useQueryClient()
  // Префикс ['tasks'] обновляет и список, и главную
  const invalidate = () => queryClient.invalidateQueries({ queryKey: ['tasks'] })

  const create = useMutation({ mutationFn: createTask, onSuccess: invalidate })
  const update = useMutation({
    mutationFn: ({ id, payload }: { id: string; payload: TaskUpdateRequest }) =>
      updateTask(id, payload),
    onSuccess: invalidate,
  })
  const remove = useMutation({ mutationFn: deleteTask, onSuccess: invalidate })

  return { create, update, remove }
}