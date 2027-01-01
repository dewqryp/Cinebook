import { useState } from 'react'
import { Link, NavLink, Outlet } from 'react-router-dom'
import { ArrowUpRight, Menu, Ticket, X } from 'lucide-react'
import { useAuth } from '@/features/auth/useAuth'
import { Button } from '@/shared/ui/button'

export function AppLayout() {
  const { email } = useAuth()
  const [menuOpen, setMenuOpen] = useState(false)

  const closeMenu = () => setMenuOpen(false)

  return (
    <div className="app-shell">
      <header className="site-header">
        <div className="site-header__inner">
          <Link className="brand" to="/" aria-label="CineBook home" onClick={closeMenu}>
            <span className="brand__mark" aria-hidden="true">C</span>
            <span>Cine<span>Book</span></span>
          </Link>

          <button
            className="mobile-menu-toggle"
            type="button"
            aria-label={menuOpen ? 'Close navigation' : 'Open navigation'}
            aria-expanded={menuOpen}
            onClick={() => setMenuOpen((open) => !open)}
          >
            {menuOpen ? <X size={20} /> : <Menu size={20} />}
          </button>

          <nav className={`site-nav${menuOpen ? ' site-nav--open' : ''}`} aria-label="Main navigation">
            {email && (
              <>
                <NavLink to="/movies" onClick={closeMenu}>Programme</NavLink>
                <NavLink to="/account" onClick={closeMenu}>My bookings</NavLink>
              </>
            )}
            {email ? (
              <div className="site-nav__account">
                <span className="account-email">{email}</span>
                <Link
                  className="account-link"
                  to="/account"
                  onClick={closeMenu}
                  aria-label="Open account"
                >
                  <Ticket size={17} />
                </Link>
              </div>
            ) : (
              <div className="site-nav__actions">
                <Link className="sign-in-link" to="/sign-in" onClick={closeMenu}>Sign in</Link>
                <Button asChild size="small">
                  <Link to="/register" onClick={closeMenu}>
                    Join CineBook <ArrowUpRight size={15} />
                  </Link>
                </Button>
              </div>
            )}
          </nav>
        </div>
      </header>

      <main className="main-content">
        <Outlet />
      </main>

      <footer className="site-footer">
        <Link className="brand brand--footer" to="/">
          <span className="brand__mark" aria-hidden="true">C</span>
          <span>Cine<span>Book</span></span>
        </Link>
        <p>Real screenings. Your seat, your choice.</p>
        <span className="site-footer__note">Payment processing is not available in this experience.</span>
      </footer>
    </div>
  )
}
