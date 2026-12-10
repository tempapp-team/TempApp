import { Navigate, Outlet } from 'react-router-dom'
import { useAuth } from '../hooks/useAuth'

export function GuestRoute() {
  const { user, isLoading } = useAuth()

  if (isLoading) return <p className="center-text">Загрузка…</p>
  if (user) return <Navigate to="/" replace />
  return <Outlet />
}