export type AgeRating = 'G' | 'PG' | 'PG_13' | 'R' | 'NC_17'
export type ScreeningSeatStatus = 'AVAILABLE' | 'HELD' | 'BOOKED'
export type BookingStatus = 'PENDING' | 'CONFIRMED' | 'CANCELLED' | 'EXPIRED'
export type PaymentStatus = 'PENDING' | 'APPROVED' | 'FAILED' | 'REFUNDED'

export interface Movie {
  id: number
  title: string
  description: string | null
  durationMinutes: number
  ageRating: AgeRating
  createdAt: string
}

export interface Screening {
  id: number
  movieId: number
  movieTitle: string
  hallId: number
  hallName: string
  startTime: string
  endTime: string
  price: number | string
  createdAt: string
}

export interface ScreeningSeat {
  id: number
  screeningId: number
  seatId: number
  rowNumber: number
  seatNumber: number
  status: ScreeningSeatStatus
  createdAt: string
}

export interface Booking {
  id: number
  bookingNumber: string
  screeningId: number
  movieId: number
  movieTitle: string
  hallId: number
  hallName: string
  screeningStartTime: string
  screeningEndTime: string
  totalPrice: number | string
  status: BookingStatus
  expiresAt: string
  createdAt: string
  updatedAt: string
}

export interface BookingSeat {
  id: number
  bookingId: number
  screeningSeatId: number
  seatId: number
  rowNumber: number
  seatNumber: number
  seatStatus: ScreeningSeatStatus
  createdAt: string
}

export interface Payment {
  id: number
  bookingId: number
  amount: number | string
  status: PaymentStatus
  transactionId: string | null
  createdAt: string
  updatedAt: string
}

export interface User {
  id: number
  email: string
  firstName: string
  secondName: string
  createdAt: string
}

export interface BackendError {
  timestamp: string
  error: string
  message: string
  status: number
  path: string
}

export interface UserRegistration {
  email: string
  password: string
  firstName: string
  secondName: string
}

export interface PasswordChange {
  oldPassword: string
  newPassword: string
}

export interface BookingCreate {
  screeningId: number
  screeningSeatIds: number[]
}

export interface PaymentCreate {
  bookingId: number
  amount: number
}
