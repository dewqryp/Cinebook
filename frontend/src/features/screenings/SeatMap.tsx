import type { ScreeningSeat } from '@/shared/api/types'

interface SeatMapProps {
  seats: ScreeningSeat[]
  selectedIds: number[]
  onToggle: (seatId: number) => void
}

export function SeatMap({ seats, selectedIds, onToggle }: SeatMapProps) {
  const rows = new Map<number, ScreeningSeat[]>()
  for (const seat of seats) {
    rows.set(seat.rowNumber, [...(rows.get(seat.rowNumber) ?? []), seat])
  }

  return (
    <div className="seat-map" aria-label="Screening seat availability">
      <div className="seat-map__screen">
        <span>SCREEN</span>
      </div>
      <div className="seat-map__rows">
        {Array.from(rows.entries())
          .sort(([a], [b]) => a - b)
          .map(([rowNumber, rowSeats]) => (
            <div className="seat-row" key={rowNumber}>
              <span className="seat-row__label" aria-hidden="true">{rowNumber}</span>
              <div className="seat-row__seats" role="group" aria-label={`Row ${rowNumber}`}>
                {rowSeats
                  .sort((a, b) => a.seatNumber - b.seatNumber)
                  .map((seat) => {
                    const selected = selectedIds.includes(seat.id)
                    const available = seat.status === 'AVAILABLE'
                    const label = `Row ${seat.rowNumber}, seat ${seat.seatNumber}, ${selected ? 'selected' : seat.status.toLowerCase()}`
                    return (
                      <button
                        key={seat.id}
                        className={`seat${selected ? ' seat--selected' : ''}${!available ? ' seat--unavailable' : ''}`}
                        type="button"
                        disabled={!available}
                        aria-label={label}
                        aria-pressed={selected}
                        onClick={() => onToggle(seat.id)}
                      >
                        {seat.seatNumber}
                      </button>
                    )
                  })}
              </div>
              <span className="seat-row__label" aria-hidden="true">{rowNumber}</span>
            </div>
          ))}
      </div>
      <div className="seat-legend" aria-label="Seat key">
        <span><i className="seat-legend__key seat-legend__key--available" />Available</span>
        <span><i className="seat-legend__key seat-legend__key--selected" />Your selection</span>
        <span><i className="seat-legend__key seat-legend__key--unavailable" />Held or booked</span>
      </div>
    </div>
  )
}
