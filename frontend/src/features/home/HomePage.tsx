import { ArrowDown, ArrowRight, Clapperboard, TicketCheck } from 'lucide-react'
import { motion, useReducedMotion } from 'framer-motion'
import { Link } from 'react-router-dom'
import { useQuery } from '@tanstack/react-query'
import { useAuth } from '@/features/auth/useAuth'
import { MovieCard } from '@/features/movies/MovieCard'
import { ErrorState, LoadingState } from '@/features/shared/Feedback'
import { movieApi } from '@/shared/api/services'
import { queryKeys } from '@/shared/lib/queryKeys'
import { Button } from '@/shared/ui/button'

export function HomePage() {
  const { email } = useAuth()
  const reduceMotion = useReducedMotion()
  const moviesQuery = useQuery({
    queryKey: queryKeys.movies(),
    queryFn: movieApi.list,
    enabled: Boolean(email),
  })

  return (
    <>
      <section className="home-hero">
        <div className="home-hero__copy">
          <h1>Find the film.<br /><span>Find your seat.</span></h1>
          <p>Explore the live programme, compare screening times, and reserve the seats you want.</p>
          <div className="home-hero__actions">
            {email ? (
              <Button asChild size="default">
                <Link to="/movies">Browse films <ArrowRight size={17} /></Link>
              </Button>
            ) : (
              <>
                <Button asChild>
                  <Link to="/register">Create your account <ArrowRight size={17} /></Link>
                </Button>
                <Link className="home-hero__secondary" to="/sign-in">Already a member? Sign in</Link>
              </>
            )}
          </div>
          <div className="home-hero__facts">
            <span><Clapperboard size={17} /> Live film listings</span>
            <span><TicketCheck size={17} /> Seat-by-seat availability</span>
          </div>
        </div>
        <motion.div
          className="programme-ticket"
          aria-hidden="true"
          initial={reduceMotion ? false : { opacity: 0, y: 24, rotate: -1 }}
          animate={{ opacity: 1, y: 0, rotate: 3 }}
          transition={reduceMotion ? { duration: 0 } : { duration: 0.72, ease: [0.22, 0.8, 0.24, 1] }}
        >
          <div className="programme-ticket__top">
            <span>CINEBOOK</span>
            <span>ADMIT ONE</span>
          </div>
          <div className="programme-ticket__hole programme-ticket__hole--left" />
          <div className="programme-ticket__hole programme-ticket__hole--right" />
          <div className="programme-ticket__body">
            <span>YOUR NIGHT</span>
            <strong>Starts<br />with a<br /><em>choice.</em></strong>
          </div>
          <div className="programme-ticket__bottom">
            <span>FILM / TIME / SEAT</span>
            <span className="ticket-barcode" />
          </div>
        </motion.div>
        <a className="home-hero__scroll" href="#programme">
          <span>Scroll to programme</span><ArrowDown size={16} />
        </a>
      </section>

      <section className="home-programme section-wrap" id="programme">
        <div className="section-heading">
          <div>
            <span className="section-heading__rule" />
            <h2>{email ? 'On the programme' : 'Your next screening starts here'}</h2>
            <p>
              {email
                ? 'Films currently listed by CineBook.'
                : 'Sign in to browse the current film and screening listings.'}
            </p>
          </div>
          {email && (
            <Button asChild variant="outline">
              <Link to="/movies">View full programme <ArrowRight size={16} /></Link>
            </Button>
          )}
        </div>

        {!email && (
          <div className="login-prompt">
            <p>The live catalogue is available to signed-in CineBook members.</p>
            <Button asChild variant="secondary" size="small">
              <Link to="/sign-in">Sign in to continue</Link>
            </Button>
          </div>
        )}

        {email && moviesQuery.isPending && <LoadingState label="Loading the current programme…" />}
        {email && moviesQuery.isError && (
          <ErrorState error={moviesQuery.error} onRetry={() => void moviesQuery.refetch()} />
        )}
        {email && moviesQuery.data?.length === 0 && (
          <div className="catalog-empty">
            <p>No films are listed in the live catalogue yet.</p>
          </div>
        )}
        {email && moviesQuery.data && moviesQuery.data.length > 0 && (
          <div className="movie-grid movie-grid--home">
            {moviesQuery.data.slice(0, 3).map((movie, index) => (
              <MovieCard key={movie.id} movie={movie} index={index} />
            ))}
          </div>
        )}
      </section>
    </>
  )
}
