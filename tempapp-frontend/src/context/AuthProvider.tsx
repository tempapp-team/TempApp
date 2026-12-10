import { useCallback, useEffect, useMemo, useState, type ReactNode } from 'react'
import { fetchMe, loginRequest, logoutRequest, registerRequest } from '../api/auth'
import { AUTH_EXPIRED_EVENT } from '../api/client'
import { tokenStorage } from '../api/tokenStorage'
import type { LoginRequest, RegisterRequest, User } from '../types'
import { AuthContext, type AuthContextValue } from './AuthContext'

const hasStoredTokens = () => Boolean(tokenStorage.getAccess() || tokenStorage.getRefresh())

export function AuthProvider({ children }: { children: ReactNode }) {
  const [user, setUser] = useState<User | null>(null)
  const [isLoading, setIsLoading] = useState<boolean>(hasStoredTokens)

  useEffect(() => {
    if (!hasStoredTokens()) return
    let cancelled = false
    fetchMe()
      .then((me) => {
        if (!cancelled) setUser(me)
      })
      .catch(() => tokenStorage.clear())
      .finally(() => {
        if (!cancelled) setIsLoading(false)
      })
    return () => {
      cancelled = true
    }
  }, [])

  useEffect(() => {
    const onExpired = () => setUser(null)
    window.addEventListener(AUTH_EXPIRED_EVENT, onExpired)
    return () => window.removeEventListener(AUTH_EXPIRED_EVENT, onExpired)
  }, [])

  const login = useCallback(async (payload: LoginRequest) => {
    const tokens = await loginRequest(payload)
    tokenStorage.set(tokens)
    setUser(await fetchMe())
  }, [])

  const register = useCallback(
    async (payload: RegisterRequest) => {
      await registerRequest(payload)
      await login({ email: payload.email, password: payload.password })
    },
    [login],
  )

  const logout = useCallback(async () => {
    const refreshToken = tokenStorage.getRefresh()
    try {
      if (refreshToken) await logoutRequest(refreshToken)
    } catch {
      // Выходим локально, даже если сервер не ответил
    }
    tokenStorage.clear()
    setUser(null)
  }, [])

  const value = useMemo<AuthContextValue>(
    () => ({ user, isLoading, login, register, logout }),
    [user, isLoading, login, register, logout],
  )

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>
}