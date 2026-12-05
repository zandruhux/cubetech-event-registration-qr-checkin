import { Link, Outlet, useNavigation } from 'react-router'

export default function Layout() {
  const isLoading = useNavigation().state === 'loading'

  return (
    <>
      <header className="site-header">
        <Link to="/" className="brand">Event Check-in</Link>
        <nav>
          <Link to="/">Events</Link>
          <Link to="/tickets">My ticket</Link>
        </nav>
      </header>
      <main className="container">
        {isLoading && <p className="hint" role="status">Loading…</p>}
        <Outlet />
      </main>
    </>
  )
}
