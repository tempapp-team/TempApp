import { useMutation, useQueryClient } from '@tanstack/react-query'
import { createEvent, deleteEvent, updateEvent, type EventPayload } from '../api/events'

export function useEventMutations() {
  const queryClient = useQueryClient()
  const invalidate = () => queryClient.invalidateQueries({ queryKey: ['events'] })

  const create = useMutation({ mutationFn: createEvent, onSuccess: invalidate })
  const update = useMutation({
    mutationFn: ({ id, payload }: { id: string; payload: EventPayload }) => updateEvent(id, payload),
    onSuccess: invalidate,
  })
  const remove = useMutation({ mutationFn: deleteEvent, onSuccess: invalidate })

  return { create, update, remove }
}