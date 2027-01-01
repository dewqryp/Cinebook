import { apiClient, createBasicAuthorization, publicClient } from './client'
import type {
  Booking,
  BookingCreate,
  BookingSeat,
  Movie,
  PasswordChange,
  Payment,
  PaymentCreate,
  Screening,
  ScreeningSeat,
  User,
  UserRegistration,
} from './types'

export const authApi = {
  register: async (request: UserRegistration) =>
    (await publicClient.post<User>('/users/register', request)).data,
  verifyCredentials: async (email: string, password: string) => {
    await publicClient.get<Movie[]>('/movies', {
      headers: { Authorization: createBasicAuthorization(email, password) },
    })
  },
  changePassword: async (email: string, request: PasswordChange) =>
    (
      await apiClient.patch<User>(
        `/users/password/${encodeURIComponent(email)}`,
        request,
      )
    ).data,
}

export const movieApi = {
  list: async () => (await apiClient.get<Movie[]>('/movies')).data,
  search: async (title: string) =>
    (await apiClient.get<Movie[]>('/movies/search', { params: { title } })).data,
  get: async (id: number) => (await apiClient.get<Movie>(`/movies/${id}`)).data,
}

export const screeningApi = {
  list: async () =>
    (await apiClient.get<Screening[]>('/screenings')).data,
  get: async (id: number) =>
    (await apiClient.get<Screening>(`/screenings/${id}`)).data,
  seats: async (screeningId: number) =>
    (
      await apiClient.get<ScreeningSeat[]>(
        `/screening-seats/screening/${screeningId}`,
      )
    ).data,
}

export const bookingApi = {
  list: async () => (await apiClient.get<Booking[]>('/bookings')).data,
  get: async (id: number) => (await apiClient.get<Booking>(`/bookings/${id}`)).data,
  create: async (request: BookingCreate) =>
    (await apiClient.post<Booking>('/bookings', request)).data,
  cancel: async (id: number) =>
    (await apiClient.post<Booking>(`/bookings/${id}/cancel`)).data,
  seats: async (bookingId: number) =>
    (
      await apiClient.get<BookingSeat[]>(
        `/booking-seats/booking/${bookingId}`,
      )
    ).data,
}

export const paymentApi = {
  forBooking: async (bookingId: number) =>
    (
      await apiClient.get<Payment[]>(`/payments/booking/${bookingId}`)
    ).data,
  create: async (request: PaymentCreate) =>
    (await apiClient.post<Payment>('/payments', request)).data,
}
