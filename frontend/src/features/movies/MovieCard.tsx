import { ArrowUpRight, Clock3 } from 'lucide-react'
import { Link } from 'react-router-dom'
import type { Movie } from '@/shared/api/types'
import { Button } from '@/shared/ui/button'
import { Badge } from '@/shared/ui/badge'

export function MovieCard({ movie, index = 0 }: { movie: Movie; index?: number }) {
  return (
    <article className={`movie-card movie-card--tone-${index % 4}`}>
      <Link
        className="movie-card__art"
        to={`/movies/${movie.id}`}
        aria-label={`View ${movie.title}`}
      >
        <span className="movie-card__rule" aria-hidden="true" />
        <span className="movie-card__art-label" aria-hidden="true">CINEBOOK / PROGRAMME</span>
        <strong aria-hidden="true">{movie.title}</strong>
        <span className="movie-card__art-rating" aria-hidden="true">{movie.ageRating}</span>
      </Link>
      <div className="movie-card__body">
        <div className="movie-card__title-row">
          <h2><Link to={`/movies/${movie.id}`}>{movie.title}</Link></h2>
          <Badge variant="neutral">{movie.ageRating}</Badge>
        </div>
        <p className="movie-card__description">
          {movie.description || 'No description has been provided for this film.'}
        </p>
        <div className="movie-card__meta">
          <span><Clock3 size={15} /> {movie.durationMinutes} min</span>
          <Button asChild variant="ghost" size="small">
            <Link to={`/movies/${movie.id}`}>
              Showtimes <ArrowUpRight size={15} />
            </Link>
          </Button>
        </div>
      </div>
    </article>
  )
}
