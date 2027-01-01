import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { ArrowLeft, ArrowRight, Clock3, ShieldAlert } from 'lucide-react'
import { useEffect, useState } from 'react'
import { Link, useParams } from 'react-router-dom'
import { ErrorState, LoadingState } from '@/features/shared/Feedback'
import { ApiError } from '@/shared/api/client'
import { bookingApi, paymentApi } from '@/shared/api/services'
import { formatAmount, formatDateTime } from '@/shared/lib/format'
import { queryKeys } from '@/shared/lib/queryKeys'
import { Badge } from '@/shared/ui/badge'
import { Button } from '@/shared/ui/button'

export function BookingPage() {
  const bookingId = Number(useParams().bookingId)
  const [now, setNow] = useState(Date.now)
  const queryClient = useQueryClient()
  const validId = Number.isInteger(bookingId) && bookingId > 0

  useEffect(() => {
    const timer = window.setInterval(() => setNow(Date.now()), 15_000)
    return () => window.clearInterval(timer)
  }, [])

  const bookingQuery = useQuery({
    queryKey: queryKeys.booking(bookingId),
    queryFn: () => bookingApi.get(bookingId),
    enabled: validId,
  })
  const seatsQuery = useQuery({
    queryKey: queryKeys.bookingSeats(bookingId),
    queryFn: () => bookingApi.seats(bookingId),
    enabled: validId && bookingQuery.isSuccess,
  })
  const paymentsQuery = useQuery({
    queryKey: queryKeys.payments(bookingId),
    queryFn: () => paymentApi.forBooking(bookingId),
    enabled: validId && bookingQuery.isSuccess,
  })
  const cancelMutation = useMutation({
    mutationFn: () => bookingApi.cancel(bookingId),
    onSuccess: () => {
      void queryClient.invalidateQueries({ queryKey: queryKeys.booking(bookingId) })
      void queryClient.invalidateQueries({ queryKey: queryKeys.bookings() })
      void queryClient.invalidateQueries({ queryKey: queryKeys.bookingSeats(bookingId) })
      void queryClient.invalidateQueries({
        queryKey: queryKeys.screeningSeats(bookingQuery.data?.screeningId ?? -1),
      })
    },
  })
  const paymentMutation = useMutation({
    mutationFn: paymentApi.create,
    onSuccess: () => {
      void queryClient.invalidateQueries({ queryKey: queryKeys.payments(bookingId) })
    },
  })

  if (!validId) return <div className="page-section"><ErrorState error={new Error('This booking address is not valid.')} /></div>
  if (bookingQuery.isPending) return <div className="page-section"><LoadingState label="Loading your booking…" /></div>
  if (bookingQuery.isError) return <div className="page-section"><ErrorState error={bookingQuery.error} onRetry={() => void bookingQuery.refetch()} /></div>

  const booking = bookingQuery.data
  const paymentRecords = paymentsQuery.data ?? []
  const hasPendingPayment = paymentRecords.some((payment) => payment.status === 'PENDING')
  const hasApprovedRecord = paymentRecords.some((payment) => payment.status === 'APPROVED')
  const paymentWindowOpen =
    booking.status === 'PENDING' &&
    new Date(booking.expiresAt).getTime() > now
  const cancellationAllowed =
    (booking.status === 'PENDING' || booking.status === 'CONFIRMED') &&
    now <= new Date(booking.screeningStartTime).getTime() - 2 * 60 * 60 * 1000

  return (
    <section className="page-section booking-page">
      <Link className="back-link" to="/account"><ArrowLeft size={16} /> Back to your bookings</Link>
      <div className="page-title-block booking-page__title">
        <span className="section-heading__rule" />
        <div className="booking-page__title-row">
          <div>
            <h1>Your booking</h1>
            <p>Reference {booking.bookingNumber}</p>
          </div>
          <Badge variant={booking.status === 'CONFIRMED' ? 'confirmed' : booking.status === 'PENDING' ? 'pending' : 'unavailable'}>
            {booking.status}
          </Badge>
        </div>
      </div>

      <div className="booking-detail-grid">
        <div className="booking-detail-main">
          <section className="booking-film">
            <div className="booking-film__stamp" aria-hidden="true">CB</div>
            <div>
              <span className="booking-film__label">FEATURE</span>
              <h2>{booking.movieTitle}</h2>
              <p>{booking.hallName}</p>
            </div>
          </section>

          <section className="booking-info-section">
            <h2>Screening</h2>
            <div className="booking-info-line">
              <span><Clock3 size={16} /> Starts</span>
              <strong>{formatDateTime(booking.screeningStartTime)}</strong>
            </div>
            <div className="booking-info-line">
              <span>Ends</span>
              <strong>{formatDateTime(booking.screeningEndTime)}</strong>
            </div>
          </section>

          <section className="booking-info-section">
            <h2>Your seats</h2>
            {seatsQuery.isPending && <LoadingState label="Loading seat details…" />}
            {seatsQuery.isError && <ErrorState error={seatsQuery.error} onRetry={() => void seatsQuery.refetch()} />}
            {seatsQuery.data && seatsQuery.data.length === 0 && (
              <p className="muted-copy">Seat details are not available for this booking.</p>
            )}
            {seatsQuery.data && seatsQuery.data.length > 0 && (
              <div className="booking-seat-list">
                {seatsQuery.data.map((seat) => (
                  <span key={seat.id}>Row {seat.rowNumber} <strong>Seat {seat.seatNumber}</strong></span>
                ))}
              </div>
            )}
          </section>
        </div>

        <aside className="booking-side">
          <div className="booking-total">
            <span>Booking total</span>
            <strong>{formatAmount(booking.totalPrice)}</strong>
            <small>Currency not specified by the backend.</small>
          </div>

          {booking.status === 'PENDING' && (
            <div className="hold-status">
              <Clock3 size={17} />
              <p>
                {paymentWindowOpen
                  ? `Seat hold expires ${formatDateTime(booking.expiresAt)}.`
                  : 'This reservation hold has expired. Refresh your bookings for the latest status.'}
              </p>
            </div>
          )}

          <section className="payment-panel">
            <span className="payment-panel__eyebrow">PAYMENT RECORD</span>
            <h2>{hasApprovedRecord ? 'Status reported by CineBook' : 'No card. No charge.'}</h2>
            <p>
              CineBook has no payment processor. Creating a record below only stores a
              <strong> PENDING </strong> entry—it does not charge a card or confirm this booking.
            </p>

            {paymentsQuery.isPending && <LoadingState label="Checking payment records…" />}
            {paymentsQuery.isError && <ErrorState error={paymentsQuery.error} onRetry={() => void paymentsQuery.refetch()} />}

            {paymentRecords.length > 0 && (
              <div className="payment-records">
                {paymentRecords.map((payment) => (
                  <div className="payment-record" key={payment.id}>
                    <span>Record #{payment.id}</span>
                    <Badge variant={payment.status === 'APPROVED' ? 'confirmed' : payment.status === 'PENDING' ? 'pending' : 'unavailable'}>
                      {payment.status}
                    </Badge>
                    <small>{formatAmount(payment.amount)}</small>
                  </div>
                ))}
                {hasPendingPayment && (
                  <p className="payment-honesty"><ShieldAlert size={16} /> Pending is not a successful payment.</p>
                )}
              </div>
            )}

            {!paymentsQuery.isPending &&
              !paymentsQuery.isError &&
              paymentRecords.length === 0 &&
              paymentWindowOpen && (
                <Button
                  className="payment-panel__button"
                  disabled={paymentMutation.isPending || seatsQuery.isError}
                  onClick={() =>
                    paymentMutation.mutate({
                      bookingId,
                      amount: Number(booking.totalPrice),
                    })
                  }
                >
                  {paymentMutation.isPending ? 'Saving pending record…' : 'Create pending payment record'}
                  <ArrowRight size={16} />
                </Button>
              )}
            {paymentMutation.isSuccess && (
              <p className="payment-honesty" role="status">
                <ShieldAlert size={16} /> Record saved as {paymentMutation.data.status}. No charge was made.
              </p>
            )}
            {paymentMutation.isError && (
              <p className="form-alert" role="alert">
                {(paymentMutation.error as Error).message}
                {paymentMutation.error instanceof ApiError && paymentMutation.error.status === 409
                  ? ' Refresh the booking before trying again.'
                  : ''}
              </p>
            )}
            {!paymentWindowOpen && booking.status === 'PENDING' && (
              <p className="muted-copy">A pending or expired booking cannot start a payment record.</p>
            )}
          </section>

          {cancellationAllowed && (
            <div className="cancel-booking">
              <p>Cancellation closes two hours before the screening. The server makes the final decision.</p>
              {cancelMutation.isError && <p className="form-alert" role="alert">{(cancelMutation.error as Error).message}</p>}
              <Button
                type="button"
                variant="outline"
                disabled={cancelMutation.isPending}
                onClick={() => cancelMutation.mutate()}
              >
                {cancelMutation.isPending ? 'Cancelling…' : 'Cancel booking'}
              </Button>
            </div>
          )}
        </aside>
      </div>
    </section>
  )
}
