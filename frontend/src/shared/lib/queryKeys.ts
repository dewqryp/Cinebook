export const queryKeys = {
  movies: (search = '') => ['movies', search] as const,
  movie: (id: number) => ['movie', id] as const,
  screenings: () => ['screenings'] as const,
  screening: (id: number) => ['screening', id] as const,
  screeningSeats: (screeningId: number) =>
    ['screening-seats', screeningId] as const,
  bookings: () => ['bookings'] as const,
  booking: (id: number) => ['booking', id] as const,
  bookingSeats: (bookingId: number) => ['booking-seats', bookingId] as const,
  payments: (bookingId: number) => ['payments', bookingId] as const,
}
