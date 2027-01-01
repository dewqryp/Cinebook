import { useQueryClient } from '@tanstack/react-query'
import {
  useCallback,
  useMemo,
  useState,
  type PropsWithChildren,
} from 'react'
import { clearApiCredentials, setApiCredentials } from '@/shared/api/client'
import { authApi } from '@/shared/api/services'
import type { PasswordChange } from '@/shared/api/types'
import { AuthContext } from './auth-context'

export function AuthProvider({ children }: PropsWithChildren) {
  const [email, setEmail] = useState<string | null>(null)
  const queryClient = useQueryClient()

  const signIn = useCallback(async (address: string, password: string) => {
    const normalizedEmail = address.trim().toLowerCase()
    await authApi.verifyCredentials(normalizedEmail, password)
    queryClient.clear()
    setApiCredentials(normalizedEmail, password)
    setEmail(normalizedEmail)
  }, [queryClient])

  const changePassword = useCallback(async (request: PasswordChange) => {
    if (!email) throw new Error('You must be signed in to change your password.')
    await authApi.changePassword(email, request)
    setApiCredentials(email, request.newPassword)
  }, [email])

  const signOut = useCallback(() => {
    clearApiCredentials()
    setEmail(null)
    queryClient.clear()
  }, [queryClient])

  const value = useMemo(
    () => ({ email, signIn, changePassword, signOut }),
    [email, signIn, changePassword, signOut],
  )

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>
}
