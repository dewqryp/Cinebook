import { createContext } from 'react'

export interface AuthContextValue {
  email: string | null
  signIn: (email: string, password: string) => Promise<void>
  changePassword: (request: import('@/shared/api/types').PasswordChange) => Promise<void>
  signOut: () => void
}

export const AuthContext = createContext<AuthContextValue | null>(null)
