import { AlertCircle, LoaderCircle } from 'lucide-react'
import type { ReactNode } from 'react'
import { Button } from '@/shared/ui/button'
import { toApiError } from '@/shared/api/client'

export function LoadingState({ label = 'Loading live CineBook data…' }: { label?: string }) {
  return (
    <div className="loading-state" role="status">
      <LoaderCircle className="loading-state__icon" size={20} />
      <span>{label}</span>
    </div>
  )
}

export function ErrorState({
  error,
  onRetry,
}: {
  error: unknown
  onRetry?: () => void
}) {
  const message = toApiError(error).message
  return (
    <div className="error-state" role="alert">
      <AlertCircle size={19} aria-hidden="true" />
      <div>
        <strong>We couldn’t load this right now.</strong>
        <p>{message}</p>
        {onRetry && (
          <Button variant="outline" size="small" onClick={onRetry}>
            Try again
          </Button>
        )}
      </div>
    </div>
  )
}

export function EmptyState({
  title,
  detail,
  action,
}: {
  title: string
  detail: string
  action?: ReactNode
}) {
  return (
    <div className="empty-state">
      <span className="empty-state__mark" aria-hidden="true">—</span>
      <h2>{title}</h2>
      <p>{detail}</p>
      {action}
    </div>
  )
}
