import axios, {
  type AxiosError,
  type InternalAxiosRequestConfig,
} from 'axios'
import type { BackendError } from './types'

export class ApiError extends Error {
  readonly status?: number
  readonly path?: string

  constructor(message: string, status?: number, path?: string) {
    super(message)
    this.name = 'ApiError'
    this.status = status
    this.path = path
  }
}

const apiBaseUrl = import.meta.env.VITE_API_BASE_URL || '/api/v1'
let authorizationHeader: string | null = null

export function createBasicAuthorization(email: string, password: string) {
  const bytes = new TextEncoder().encode(`${email}:${password}`)
  const binary = Array.from(bytes, (byte) => String.fromCharCode(byte)).join('')
  return `Basic ${window.btoa(binary)}`
}

export function setApiCredentials(email: string, password: string) {
  authorizationHeader = createBasicAuthorization(email, password)
}

export function clearApiCredentials() {
  authorizationHeader = null
}

function mapAxiosError(error: AxiosError<BackendError>) {
  const response = error.response
  if (response) {
    const body = response.data
    return new ApiError(
      body?.message || response.statusText || 'The request could not be completed.',
      response.status,
      body?.path,
    )
  }

  return new ApiError(
    'CineBook could not reach its API. Check the server connection and try again.',
  )
}

export function toApiError(error: unknown): ApiError {
  if (error instanceof ApiError) return error
  if (axios.isAxiosError<BackendError>(error)) return mapAxiosError(error)
  return new ApiError('Something unexpected happened. Please try again.')
}

export const apiClient = axios.create({
  baseURL: apiBaseUrl,
  timeout: 15_000,
  headers: { Accept: 'application/json' },
})

apiClient.interceptors.request.use((config: InternalAxiosRequestConfig) => {
  if (authorizationHeader) {
    config.headers.set('Authorization', authorizationHeader)
  }
  return config
})

apiClient.interceptors.response.use(
  (response) => response,
  (error: AxiosError<BackendError>) => Promise.reject(mapAxiosError(error)),
)

export const publicClient = axios.create({
  baseURL: apiBaseUrl,
  timeout: 15_000,
  headers: { Accept: 'application/json' },
})

publicClient.interceptors.response.use(
  (response) => response,
  (error: AxiosError<BackendError>) => Promise.reject(mapAxiosError(error)),
)
