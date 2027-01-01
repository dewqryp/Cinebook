import { lazy, Suspense } from 'react'
import { BrowserRouter, Route, Routes } from 'react-router-dom'
import { AppLayout } from './AppLayout'
import { AppProviders } from './AppProviders'
import { RequireAuth } from '@/features/auth/RequireAuth'
import { RequireGuest } from '@/features/auth/RequireGuest'
import { LoadingState } from '@/features/shared/Feedback'

const HomePage = lazy(() =>
  import('@/features/home/HomePage').then((module) => ({ default: module.HomePage })),
)
const MovieListPage = lazy(() =>
  import('@/features/movies/MovieListPage').then((module) => ({ default: module.MovieListPage })),
)
const MovieDetailPage = lazy(() =>
  import('@/features/movies/MovieDetailPage').then((module) => ({ default: module.MovieDetailPage })),
)
const SeatSelectionPage = lazy(() =>
  import('@/features/screenings/SeatSelectionPage').then((module) => ({ default: module.SeatSelectionPage })),
)
const BookingPage = lazy(() =>
  import('@/features/bookings/BookingPage').then((module) => ({ default: module.BookingPage })),
)
const AccountPage = lazy(() =>
  import('@/features/bookings/AccountPage').then((module) => ({ default: module.AccountPage })),
)
const SignInPage = lazy(() =>
  import('@/features/auth/AuthPages').then((module) => ({ default: module.SignInPage })),
)
const SignUpPage = lazy(() =>
  import('@/features/auth/AuthPages').then((module) => ({ default: module.SignUpPage })),
)
const NotFoundPage = lazy(() =>
  import('@/features/shared/NotFoundPage').then((module) => ({ default: module.NotFoundPage })),
)

export default function App() {
  return (
    <AppProviders>
      <BrowserRouter>
        <Suspense fallback={<div className="route-loading"><LoadingState /></div>}>
          <Routes>
            <Route element={<AppLayout />}>
              <Route index element={<HomePage />} />
              <Route element={<RequireGuest />}>
                <Route path="sign-in" element={<SignInPage />} />
                <Route path="register" element={<SignUpPage />} />
              </Route>
              <Route element={<RequireAuth />}>
                <Route path="movies" element={<MovieListPage />} />
                <Route path="movies/:movieId" element={<MovieDetailPage />} />
                <Route path="screenings/:screeningId/seats" element={<SeatSelectionPage />} />
                <Route path="bookings/:bookingId" element={<BookingPage />} />
                <Route path="account" element={<AccountPage />} />
              </Route>
              <Route path="*" element={<NotFoundPage />} />
            </Route>
          </Routes>
        </Suspense>
      </BrowserRouter>
    </AppProviders>
  )
}
