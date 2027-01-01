import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { ArrowLeft, RefreshCw, TicketCheck } from 'lucide-react'
import { useState } from 'react'
import { Link, useNavigate, useParams } from 'react-router-dom'
import { SeatMap } from './SeatMap'
import { ErrorState, LoadingState } from '@/features/shared/Feedback'
import { ApiError } from '@/shared/api/client'
import { bookingApi, screeningApi } from '@/shared/api/services'
import { formatAmount, formatDateTime } from '@/shared/lib/format'
import { queryKeys } from '@/shared/lib/queryKeys'
import { Badge } from '@/shared/ui/badge'
import { Button } from '@/shared/ui/button'

export function SeatSelectionPage() {
  const screeningId = Number(useParams().screeningId)
  const navigate = useNavigate()
  const queryClient = useQueryClient()
  const [selectedIds, setSelectedIds] = useState<number[]>([])
  const [notice, setNotice] = useState('')
  const validId = Number.isInteger(screeningId) && screeningId > 0

  const screeningQuery = useQuery({
    queryKey: queryKeys.screening(screeningId),
    queryFn: () => screeningApi.get(screeningId),
    enabled: validId,
  })
  const seatsQuery = useQuery({
    queryKey: queryKeys.screeningSeats(screeningId),
    queryFn: () => screeningApi.seats(screeningId),
    enabled: validId,
    staleTime: 8_000,
    refetchInterval: 15_000,
  })
  const availableSeats = seatsQuery.data?.filter((seat) => seat.status === 'AVAILABLE') ?? []
  const availableSeatIds = new Set(availableSeats.map((seat) => seat.id))
  const selectedAvailableIds = selectedIds.filter((id) => availableSeatIds.has(id))

  const bookingMutation = useMutation({
    mutationFn: bookingApi.create,
    onSuccess: (booking) => {
      void queryClient.invalidateQueries({
        queryKey: queryKeys.screeningSeats(screeningId),
      })
      void queryClient.invalidateQueries({ queryKey: queryKeys.bookings() })
      navigate(`/bookings/${booking.id}`)
    },
    onError: (error) => {
      if (error instanceof ApiError && error.status === 409) {
        setSelectedIds([])
        setNotice('Availability changed while you were choosing. The latest seats are loaded—please select again.')
        void queryClient.invalidateQueries({
          queryKey: queryKeys.screeningSeats(screeningId),
        })
      }
    },
  })

  const toggleSeat = (seatId: number) => {
    setNotice('')
    setSelectedIds((current) =>
      current.includes(seatId)
        ? current.filter((id) => id !== seatId)
        : [...current, seatId],
    )
  }

  if (!validId) {
    return <div className="page-section"><ErrorState error={new Error('This screening address is not valid.')} /></div>
  }

  return (
    <section className="page-section seat-page">
      <Link className="back-link" to="/movies"><ArrowLeft size={16} /> Back to programme</Link>
      {screeningQuery.isPending && <LoadingState label="Loading screening…" />}
      {screeningQuery.isError && <ErrorState error={screeningQuery.error} onRetry={() => void screeningQuery.refetch()} />}
      {screeningQuery.data && (
        <>
          <div className="seat-page__header">
            <div>
              <span className="section-heading__rule" />
              <h1>Choose your seats</h1>
              <p>{screeningQuery.data.movieTitle} <span>·</span> {screeningQuery.data.hallName}</p>
              <div className="seat-page__time">
                <span>{formatDateTime(screeningQuery.data.startTime)}</span>
                <Badge variant="neutral">Screening #{screeningQuery.data.id}</Badge>
              </div>
            </div>
            <div className="availability-note">
              <span className="availability-note__pulse" />
              <span>{availableSeats.length} available</span>
              <Button
                type="button"
                variant="ghost"
                size="small"
                onClick={() => void seatsQuery.refetch()}
                disabled={seatsQuery.isFetching}
              >
                <RefreshCw size={14} className={seatsQuery.isFetching ? 'spin' : ''} />
                Refresh
              </Button>
            </div>
          </div>

          <div className="seat-workspace">
            <div className="seat-workspace__map">
              {seatsQuery.isPending && <LoadingState label="Checking current seat availability…" />}
              {seatsQuery.isError && <ErrorState error={seatsQuery.error} onRetry={() => void seatsQuery.refetch()} />}
              {seatsQuery.data?.length === 0 && (
                <div className="seat-empty">
                  <TicketCheck size={26} />
                  <h2>Seat map unavailable</h2>
                  <p>No seats have been published for this screening.</p>
                </div>
              )}
              {seatsQuery.data && seatsQuery.data.length > 0 && (
                <SeatMap
                  seats={seatsQuery.data}
                  selectedIds={selectedAvailableIds}
                  onToggle={toggleSeat}
                />
              )}
            </div>

            <aside className="booking-summary">
              <span className="booking-summary__label">YOUR SELECTION</span>
              <h2>{selectedAvailableIds.length ? `${selectedAvailableIds.length} ${selectedAvailableIds.length === 1 ? 'seat' : 'seats'}` : 'Choose a seat'}</h2>
              <div className="booking-summary__line">
                <span>Price per seat</span>
                <strong>{formatAmount(screeningQuery.data.price)}</strong>
              </div>
              <div className="booking-summary__line booking-summary__line--total">
                <span>Total</span>
                <strong>{formatAmount(Number(screeningQuery.data.price) * selectedAvailableIds.length)}</strong>
              </div>
              <p className="currency-note">Currency is not specified by the screening API.</p>
              {notice && <p className="form-alert" role="alert">{notice}</p>}
              {bookingMutation.isError && !(bookingMutation.error instanceof ApiError && bookingMutation.error.status === 409) && (
                <p className="form-alert" role="alert">{(bookingMutation.error as Error).message}</p>
              )}
              <Button
                className="booking-summary__submit"
                disabled={
                  selectedAvailableIds.length === 0 ||
                  bookingMutation.isPending ||
                  seatsQuery.isPending ||
                  screeningStarted(screeningQuery.data.startTime)
                }
                onClick={() => bookingMutation.mutate({
                  screeningId,
                  screeningSeatIds: selectedAvailableIds,
                })}
              >
                {bookingMutation.isPending ? 'Reserving seats…' : 'Reserve selected seats'}
              </Button>
              <p className="hold-note">A reservation creates a 10-minute pending hold. The server confirms availability when you submit.</p>
            </aside>
          </div>
        </>
      )}
    </section>
  )
}

function screeningStarted(value: string) {
  return new Date(value).getTime() <= Date.now()
}
