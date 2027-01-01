import { ArrowLeft, Clock3 } from 'lucide-react'
import { Link, useParams } from 'react-router-dom'
import { useQuery } from '@tanstack/react-query'
import { ScreeningRow } from '@/features/screenings/ScreeningRow'
import { EmptyState, ErrorState, LoadingState } from '@/features/shared/Feedback'
import { movieApi, screeningApi } from '@/shared/api/services'
import { formatDate } from '@/shared/lib/format'
import { queryKeys } from '@/shared/lib/queryKeys'
import { Badge } from '@/shared/ui/badge'

export function MovieDetailPage() {
  const movieId = Number(useParams().movieId)
  const movieQuery = useQuery({
    queryKey: queryKeys.movie(movieId),
    queryFn: () => movieApi.get(movieId),
    enabled: Number.isInteger(movieId) && movieId > 0,
  })
  const screeningsQuery = useQuery({
    queryKey: queryKeys.screenings(),
    queryFn: screeningApi.list,
    enabled: Number.isInteger(movieId) && movieId > 0,
  })
  const showings = screeningsQuery.data?.filter((screening) => screening.movieId === movieId) ?? []
  const orderedShowings = [...showings].sort((a, b) => a.startTime.localeCompare(b.startTime))

  if (!Number.isInteger(movieId) || movieId < 1) {
    return <EmptyState title="Film not found." detail="That film address is not valid." action={<Link to="/movies">Back to programme</Link>} />
  }
  if (movieQuery.isPending) return <LoadingState label="Loading film details…" />
  if (movieQuery.isError) return <ErrorState error={movieQuery.error} onRetry={() => void movieQuery.refetch()} />
  const movie = movieQuery.data

  return (
    <section className="page-section movie-detail">
      <Link className="back-link" to="/movies"><ArrowLeft size={16} /> Back to programme</Link>
      <div className="movie-detail__hero">
        <div className="movie-detail__art" aria-hidden="true">
          <span>CINEBOOK / FILM FILE</span>
          <strong>{movie.title}</strong>
          <i>{movie.ageRating}</i>
        </div>
        <div className="movie-detail__copy">
          <span className="section-heading__rule" />
          <h1>{movie.title}</h1>
          <div className="movie-detail__meta">
            <Badge variant="neutral">{movie.ageRating}</Badge>
            <span><Clock3 size={16} /> {movie.durationMinutes} minutes</span>
          </div>
          <p>{movie.description || 'No description has been provided for this film.'}</p>
        </div>
      </div>

      <div className="showtimes-section">
        <div className="section-heading section-heading--compact">
          <div>
            <span className="section-heading__rule" />
            <h2>Choose a screening</h2>
            <p>Times and prices are provided by the live schedule.</p>
          </div>
        </div>

        {screeningsQuery.isPending && <LoadingState label="Loading screening times…" />}
        {screeningsQuery.isError && <ErrorState error={screeningsQuery.error} onRetry={() => void screeningsQuery.refetch()} />}
        {screeningsQuery.data && orderedShowings.length === 0 && (
          <EmptyState title="No screenings listed." detail="There are no current showtimes for this film." />
        )}
        {orderedShowings.length > 0 && (
          <div className="showtime-days">
            {groupByDate(orderedShowings).map(([date, dayShowings]) => (
              <section className="showtime-day" key={date}>
                <h3>{formatDate(date)}</h3>
                <div className="showtime-day__rows">
                  {dayShowings.map((screening) => (
                    <ScreeningRow key={screening.id} screening={screening} />
                  ))}
                </div>
              </section>
            ))}
          </div>
        )}
      </div>
    </section>
  )
}

function groupByDate<T extends { startTime: string }>(items: T[]) {
  const groups = new Map<string, T[]>()
  for (const item of items) {
    const date = item.startTime.slice(0, 10)
    groups.set(date, [...(groups.get(date) ?? []), item])
  }
  return Array.from(groups.entries())
}
