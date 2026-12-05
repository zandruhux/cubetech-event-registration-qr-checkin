// "12 of 30 spots left", "Full" or "Ended". Shown as text, never color alone.
export default function EventStatus({ event }) {
  if (event.ended) return <strong className="status status-ended">Ended</strong>
  if (event.full) return <strong className="status status-full">Full</strong>
  return (
    <span className="status">
      {event.spotsLeft} of {event.capacity} spots left
    </span>
  )
}
