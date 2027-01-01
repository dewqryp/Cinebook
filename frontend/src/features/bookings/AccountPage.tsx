import { zodResolver } from '@hookform/resolvers/zod'
import { useQuery } from '@tanstack/react-query'
import { ArrowRight, LogOut, Ticket } from 'lucide-react'
import { useState } from 'react'
import { useForm } from 'react-hook-form'
import { Link, useNavigate } from 'react-router-dom'
import { z } from 'zod'
import { useAuth } from '@/features/auth/useAuth'
import { EmptyState, ErrorState, LoadingState } from '@/features/shared/Feedback'
import { bookingApi } from '@/shared/api/services'
import { formatAmount, formatDateTime } from '@/shared/lib/format'
import { queryKeys } from '@/shared/lib/queryKeys'
import { Badge } from '@/shared/ui/badge'
import { Button } from '@/shared/ui/button'
import { Input } from '@/shared/ui/input'
import { toApiError } from '@/shared/api/client'

const passwordSchema = z
  .object({
    oldPassword: z.string().min(8, 'Enter your current password.'),
    newPassword: z.string().min(8, 'Use at least 8 characters.').max(100),
    confirmPassword: z.string(),
  })
  .refine((value) => value.newPassword === value.confirmPassword, {
    message: 'Passwords do not match.',
    path: ['confirmPassword'],
  })

type PasswordValues = z.infer<typeof passwordSchema>

export function AccountPage() {
  const { email, signOut, changePassword } = useAuth()
  const navigate = useNavigate()
  const [formError, setFormError] = useState('')
  const [success, setSuccess] = useState('')
  const bookingsQuery = useQuery({
    queryKey: queryKeys.bookings(),
    queryFn: bookingApi.list,
  })
  const {
    register,
    handleSubmit,
    reset,
    formState: { errors, isSubmitting },
  } = useForm<PasswordValues>({ resolver: zodResolver(passwordSchema) })

  const submitPassword = async (values: PasswordValues) => {
    setFormError('')
    setSuccess('')
    try {
      await changePassword({
        oldPassword: values.oldPassword,
        newPassword: values.newPassword,
      })
      reset()
      setSuccess('Password updated. Your current session remains active.')
    } catch (error) {
      setFormError(toApiError(error).message)
    }
  }

  const leaveAccount = () => {
    signOut()
    navigate('/', { replace: true })
  }

  return (
    <section className="page-section account-page">
      <div className="page-title-block">
        <span className="section-heading__rule" />
        <h1>Your CineBook</h1>
        <p>Account details and bookings linked to your signed-in email.</p>
      </div>

      <div className="account-grid">
        <div className="account-main">
          <section className="account-section">
            <div className="account-section__heading">
              <div>
                <span className="account-section__label">ACCOUNT</span>
                <h2>{email}</h2>
              </div>
              <Button type="button" variant="ghost" size="small" onClick={leaveAccount}>
                <LogOut size={15} /> Sign out
              </Button>
            </div>
          </section>

          <section className="account-section">
            <div className="account-section__heading">
              <div>
                <span className="account-section__label">YOUR HISTORY</span>
                <h2>Bookings</h2>
              </div>
              <Button asChild variant="outline" size="small">
                <Link to="/movies">Browse films <ArrowRight size={15} /></Link>
              </Button>
            </div>
            {bookingsQuery.isPending && <LoadingState label="Loading your bookings…" />}
            {bookingsQuery.isError && <ErrorState error={bookingsQuery.error} onRetry={() => void bookingsQuery.refetch()} />}
            {bookingsQuery.data?.length === 0 && (
              <EmptyState
                title="No bookings yet."
                detail="When you reserve seats, they’ll appear here."
                action={<Button asChild><Link to="/movies">Explore the programme</Link></Button>}
              />
            )}
            {bookingsQuery.data && bookingsQuery.data.length > 0 && (
              <div className="account-bookings">
                {[...bookingsQuery.data]
                  .sort((a, b) => b.createdAt.localeCompare(a.createdAt))
                  .map((booking) => (
                    <Link className="account-booking" to={`/bookings/${booking.id}`} key={booking.id}>
                      <span className="account-booking__icon"><Ticket size={19} /></span>
                      <span className="account-booking__info">
                        <strong>{booking.movieTitle}</strong>
                        <small>{formatDateTime(booking.screeningStartTime)} · {booking.hallName}</small>
                      </span>
                      <span className="account-booking__meta">
                        <Badge variant={booking.status === 'CONFIRMED' ? 'confirmed' : booking.status === 'PENDING' ? 'pending' : 'unavailable'}>
                          {booking.status}
                        </Badge>
                        <small>{formatAmount(booking.totalPrice)}</small>
                      </span>
                      <ArrowRight size={16} className="account-booking__arrow" />
                    </Link>
                  ))}
              </div>
            )}
          </section>
        </div>

        <aside className="account-security">
          <span className="account-section__label">SECURITY</span>
          <h2>Change password</h2>
          <p>Update the password used to sign in to this account.</p>
          <form className="form-stack" onSubmit={handleSubmit(submitPassword)} noValidate>
            {formError && <p className="form-alert" role="alert">{formError}</p>}
            {success && <p className="form-success" role="status">{success}</p>}
            <label className="field">
              <span>Current password</span>
              <Input type="password" autoComplete="current-password" {...register('oldPassword')} />
              {errors.oldPassword && <small className="field-error">{errors.oldPassword.message}</small>}
            </label>
            <label className="field">
              <span>New password</span>
              <Input type="password" autoComplete="new-password" {...register('newPassword')} />
              {errors.newPassword && <small className="field-error">{errors.newPassword.message}</small>}
            </label>
            <label className="field">
              <span>Confirm new password</span>
              <Input type="password" autoComplete="new-password" {...register('confirmPassword')} />
              {errors.confirmPassword && <small className="field-error">{errors.confirmPassword.message}</small>}
            </label>
            <Button type="submit" variant="outline" disabled={isSubmitting}>
              {isSubmitting ? 'Updating…' : 'Update password'}
            </Button>
          </form>
          <p className="account-security__note">Basic credentials are held only in this page session. Signing out clears them.</p>
        </aside>
      </div>
    </section>
  )
}
