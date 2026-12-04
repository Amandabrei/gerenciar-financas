import { useState, type ReactNode } from 'react'
import { AuthContext } from './AuthContext'
import type { User } from '../types/user'

interface AuthProviderProps {
  children: ReactNode
}

export function AuthProvider({ children }: AuthProviderProps) {
  const [user, setUser] = useState<User | null>(null)
  const [accessToken, setAccessToken] = useState<string | null>(null)

  function login(authenticatedUser: User, token: string) {
    setUser(authenticatedUser)
    setAccessToken(token)
  }

  function logout() {
    setUser(null)
    setAccessToken(null)
  }

  return (
    <AuthContext.Provider value={{ user, accessToken, login, logout }}>
      {children}
    </AuthContext.Provider>
  )
}
