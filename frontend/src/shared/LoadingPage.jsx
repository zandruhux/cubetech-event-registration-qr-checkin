// Shown while the first page's data loads. The free backend host sleeps when idle,
// so the very first request can take up to a minute.
export default function LoadingPage() {
  return (
    <main className="container">
      <p>Loading…</p>
      <p className="hint">If this is the first visit in a while, the server may take up to a minute to wake up.</p>
    </main>
  )
}
