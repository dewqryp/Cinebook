import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { describe, expect, it, vi } from 'vitest'
import { SeatMap } from './SeatMap'
import type { ScreeningSeat } from '@/shared/api/types'

const seats: ScreeningSeat[] = [
  {
    id: 11,
    screeningId: 7,
    seatId: 101,
    rowNumber: 1,
    seatNumber: 1,
    status: 'AVAILABLE',
    createdAt: '2027-01-01T10:00:00',
  },
  {
    id: 12,
    screeningId: 7,
    seatId: 102,
    rowNumber: 1,
    seatNumber: 2,
    status: 'HELD',
    createdAt: '2027-01-01T10:00:00',
  },
  {
    id: 13,
    screeningId: 7,
    seatId: 103,
    rowNumber: 2,
    seatNumber: 1,
    status: 'BOOKED',
    createdAt: '2027-01-01T10:00:00',
  },
]

describe('SeatMap', () => {
  it('lets a visitor select an available seat and exposes selection state', async () => {
    const user = userEvent.setup()
    const onToggle = vi.fn()
    render(<SeatMap seats={seats} selectedIds={[]} onToggle={onToggle} />)

    const seat = screen.getByRole('button', { name: 'Row 1, seat 1, available' })
    await user.click(seat)

    expect(onToggle).toHaveBeenCalledWith(11)
    expect(seat).toHaveAttribute('aria-pressed', 'false')
  })

  it('prevents selecting seats held or booked by someone else', () => {
    render(<SeatMap seats={seats} selectedIds={[11]} onToggle={vi.fn()} />)

    expect(screen.getByRole('button', { name: 'Row 1, seat 1, selected' }))
      .toHaveAttribute('aria-pressed', 'true')
    expect(screen.getByRole('button', { name: 'Row 1, seat 2, held' })).toBeDisabled()
    expect(screen.getByRole('button', { name: 'Row 2, seat 1, booked' })).toBeDisabled()
  })
})
