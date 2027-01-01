import { Search, X } from 'lucide-react'
import { useState } from 'react'
import { useQuery } from '@tanstack/react-query'
import { MovieCard } from './MovieCard'
import { EmptyState, ErrorState, LoadingState } from '@/features/shared/Feedback'
import { movieApi } from '@/shared/api/services'
import { queryKeys } from '@/shared/lib/queryKeys'
import { Button } from '@/shared/ui/button'
import { Input } from '@/shared/ui/input'

export function MovieListPage() {
  const [search, setSearch] = useState('')
  const title = search.trim()
  const moviesQuery = useQuery({
    queryKey: queryKeys.movies(title),
    queryFn: () => (title ? movieApi.search(title) : movieApi.list()),
  })

  return (
    <section className="page-section">
      <div className="page-title-block">
        <span className="section-heading__rule" />
        <h1>The programme</h1>
        <p>Films currently listed by CineBook. Search uses the live catalogue.</p>
      </div>

      <form className="catalog-search" onSubmit={(event) => event.preventDefault()} role="search">
        <Search size={19} aria-hidden="true" />
        <Input
          type="search"
          value={search}
          onChange={(event) => setSearch(event.currentTarget.value)}
          placeholder="Search film titles"
          aria-label="Search film titles"
        />
        {search && (
          <button type="button" className="search-clear" onClick={() => setSearch('')} aria-label="Clear search">
            <X size={17} />
          </button>
        )}
        <Button type="submit" variant="outline" size="small">Search</Button>
      </form>

      <div className="catalog-result-line">
        <span>{title ? `Results for “${title}”` : 'Current listings'}</span>
        {moviesQuery.data && <span>{moviesQuery.data.length} {moviesQuery.data.length === 1 ? 'film' : 'films'}</span>}
      </div>

      {moviesQuery.isPending && <LoadingState label="Loading films…" />}
      {moviesQuery.isError && <ErrorState error={moviesQuery.error} onRetry={() => void moviesQuery.refetch()} />}
      {moviesQuery.data?.length === 0 && (
        <EmptyState
          title={title ? 'No matching films.' : 'The programme is quiet for now.'}
          detail={title ? 'Try another title or clear your search.' : 'There are no films in the current catalogue.'}
          action={title ? <Button variant="ghost" onClick={() => setSearch('')}>Clear search</Button> : undefined}
        />
      )}
      {moviesQuery.data && moviesQuery.data.length > 0 && (
        <div className="movie-grid">
          {moviesQuery.data.map((movie, index) => (
            <MovieCard key={movie.id} movie={movie} index={index} />
          ))}
        </div>
      )}
    </section>
  )
}
