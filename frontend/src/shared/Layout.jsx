import { Link, Outlet, useLocation, useNavigate, useNavigation } from 'react-router'
import { clearSession, getSession } from './session.js'

export default function Layout() {
  const isLoading = useNavigation().state === 'loading'
  const navigate = useNavigate()
  useLocation() // re-reads the session after every page change, so the menu follows sign-in and sign-out
  const session = getSession()

  function signOut() {
    clearSession()
    navigate('/staff/sign-in')
  }

  return (
    <>
      <header className="site-header">
        <Link to="/" className="brand">Event Check-in</Link>
        <nav>
          <Link to="/">Events</Link>
          <Link to="/tickets">My ticket</Link>
          <Link to="/staff">Staff</Link>
          {session && (
            <button type="button" className="link-button" onClick={signOut}>Sign out</button>
          )}
        </nav>
      </header>
      <main className="container">
        {isLoading && <p className="hint" role="status">Loading…</p>}
        <Outlet />
      </main>
    </>
  )
}
