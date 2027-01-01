import { ArrowLeft } from 'lucide-react'
import { Link } from 'react-router-dom'

export function NotFoundPage() {
  return (
    <section className="page-section not-found">
      <span className="section-heading__rule" />
      <p className="not-found__code">404 / WRONG TURN</p>
      <h1>This page isn’t on the programme.</h1>
      <p>That address doesn’t match a CineBook screen.</p>
      <Link className="back-link" to="/"><ArrowLeft size={16} /> Return to CineBook</Link>
    </section>
  )
}
