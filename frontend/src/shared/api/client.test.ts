import { describe, expect, it } from 'vitest'
import { createBasicAuthorization, toApiError } from './client'

describe('HTTP Basic auth and API errors', () => {
  it('encodes credentials as UTF-8 rather than Latin-1', () => {
    const header = createBasicAuthorization('cine@example.com', 'cinéma-123')
    const decoded = new TextDecoder().decode(
      Uint8Array.from(atob(header.slice('Basic '.length)), (character) =>
        character.charCodeAt(0),
      ),
    )

    expect(decoded).toBe('cine@example.com:cinéma-123')
  })

  it('preserves backend status and recovery message for conflicts', () => {
    const error = Object.assign(new Error('Request failed'), {
      isAxiosError: true,
      response: {
        status: 409,
        statusText: 'Conflict',
        data: {
          timestamp: '2027-01-01T10:00:00',
          error: 'Booking conflict',
          message: 'One or more selected seats are not available',
          status: 409,
          path: '/api/v1/bookings',
        },
      },
    })

    expect(toApiError(error)).toMatchObject({
      message: 'One or more selected seats are not available',
      status: 409,
      path: '/api/v1/bookings',
    })
  })

  it('shows a useful recovery message when the API cannot be reached', () => {
    const error = Object.assign(new Error('Network Error'), { isAxiosError: true })

    expect(toApiError(error).message).toContain('Check the server connection')
  })
})
