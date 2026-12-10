import { Navigate, Route, Routes } from 'react-router-dom'
import { GuestRoute } from './components/GuestRoute'
import { ProtectedRoute } from './components/ProtectedRoute'
import { AppLayout } from './layouts/AppLayout'
import CalendarPage from './pages/CalendarPage'
import HomePage from './pages/HomePage'
import LoginPage from './pages/LoginPage'
import NotificationSettingsPage from './pages/NotificationSettingsPage'
import NotificationsPage from './pages/NotificationsPage'
import PomodoroPage from './pages/PomodoroPage'
import RegisterPage from './pages/RegisterPage'
import StatisticsPage from './pages/StatisticsPage'
import TagsPage from './pages/TagsPage'
import TasksPage from './pages/TasksPage'
import TelegramPage from './pages/TelegramPage'


const Stub = ({ name }: { name: string }) => (
  <div className="page">
    <h1>{name}</h1>
    <p className="muted">Раздел в разработке.</p>
  </div>
)

export default function App() {
  return (
    <Routes>
      <Route element={<GuestRoute />}>
        <Route path="/login" element={<LoginPage />} />
        <Route path="/register" element={<RegisterPage />} />
      </Route>

      <Route element={<ProtectedRoute />}>
        <Route element={<AppLayout />}>
          <Route path="/" element={<HomePage />} />
          <Route path="/tasks" element={<TasksPage />} />
          <Route path="/tags" element={<TagsPage />} />
          <Route path="/calendar" element={<CalendarPage />} />
          <Route path="/pomodoro" element={<PomodoroPage />} />
          <Route path="/notifications" element={<NotificationsPage />} />
          <Route path="/settings/notifications" element={<NotificationSettingsPage />} />
          <Route path="/telegram" element={<TelegramPage />} />
          <Route path="/statistics" element={<StatisticsPage />} />
        </Route>
      </Route>

      <Route path="*" element={<Navigate to="/" replace />} />
    </Routes>
  )
}