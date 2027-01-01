import { ArrowRight, Clock3 } from 'lucide-react'
import { Link } from 'react-router-dom'
import type { Screening } from '@/shared/api/types'
import { formatAmount, formatTime } from '@/shared/lib/format'

export function ScreeningRow({ screening }: { screening: Screening }) {
  return (
    <Link
      className="screening-row"
      to={`/screenings/${screening.id}/seats`}
      aria-label={`Choose seats for ${screening.movieTitle} at ${formatTime(screening.startTime)}`}
    >
      <span className="screening-row__time">
        <Clock3 size={15} aria-hidden="true" />
        {formatTime(screening.startTime)}
      </span>
      <span className="screening-row__hall">{screening.hallName}</span>
      <span className="screening-row__price">
        {formatAmount(screening.price)}
        <small>per seat · currency not specified</small>
      </span>
      <span className="screening-row__action">
        Choose seats <ArrowRight size={16} aria-hidden="true" />
      </span>
    </Link>
  )
}
