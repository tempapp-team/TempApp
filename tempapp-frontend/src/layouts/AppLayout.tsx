import { NavLink, Outlet } from 'react-router-dom'
import { NotificationBell } from '../components/NotificationBell'
import { useAuth } from '../hooks/useAuth'

const navItems = [
  { to: '/', label: 'Главная', end: true },
  { to: '/tasks', label: 'Задачи' },
  { to: '/tags', label: 'Теги' },
  { to: '/calendar', label: 'Календарь' },
  { to: '/pomodoro', label: 'Pomodoro' },
  { to: '/notifications', label: 'Уведомления' },
  { to: '/settings/notifications', label: 'Настройки уведомлений' },
  { to: '/telegram', label: 'Telegram' },
  { to: '/statistics', label: 'Статистика' },
]

export function AppLayout() {
  
  const { user, logout } = useAuth()

  return (
    <div className="app-shell">
      <aside className="sidebar">
        <div className="brand">TempApp</div>
        <nav className="nav">
          {navItems.map((item) => (
            <NavLink
              key={item.to}
              to={item.to}
              end={item.end}
              className={({ isActive }) => (isActive ? 'nav-link active' : 'nav-link')}
            >
              {item.label}
            </NavLink>
          ))}
        </nav>
      </aside>

      <div className="app-main">
        <header className="topbar">
          <NotificationBell />
          <span className="topbar-user">{user?.displayName}</span>
          <button className="btn btn-secondary" onClick={() => void logout()}>
            Выйти
          </button>
        </header>
        <main className="content">
          <Outlet />
        </main>
      </div>
    </div>
  )
}