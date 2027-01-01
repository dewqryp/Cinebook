import { Navigate, Outlet } from 'react-router-dom'
import { useAuth } from './useAuth'

export function RequireGuest() {
  const { email } = useAuth()
  return email ? <Navigate to="/movies" replace /> : <Outlet />
}
