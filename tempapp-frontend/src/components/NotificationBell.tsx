import { NavLink } from 'react-router-dom'
import { useUnreadCount } from '../hooks/useUnreadNotifications'

export function NotificationBell() {
  const count = useUnreadCount()

  return (
    <NavLink to="/notifications" className="bell" aria-label="Уведомления" title="Уведомления">
      🔔
      {count > 0 && <span className="bell-badge">{count > 99 ? '99+' : count}</span>}
    </NavLink>
  )
}