import { createContext } from 'react'
import type { LoginRequest, RegisterRequest, User } from '../types'

export interface AuthContextValue {
  user: User | null
  isLoading: boolean
  login: (payload: LoginRequest) => Promise<void>
  register: (payload: RegisterRequest) => Promise<void>
  logout: () => Promise<void>
}

export const AuthContext = createContext<AuthContextValue | null>(null)