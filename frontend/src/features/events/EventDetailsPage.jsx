import { Link, useLoaderData } from 'react-router'
import { formatDate, formatTimeRange } from '../../shared/cebuTime.js'
import EventStatus from './EventStatus.jsx'

export default function EventDetailsPage() {
  const event = useLoaderData()

  return (
    <>
      <p>
        <Link to="/">← All events</Link>
      </p>

      <h1>{event.title}</h1>

      <dl className="details">
        <dt>Date</dt>
        <dd>{formatDate(event.startsAt)}</dd>
        <dt>Time</dt>
        <dd>{formatTimeRange(event.startsAt, event.endsAt)} (Cebu time)</dd>
        <dt>Venue</dt>
        <dd>{event.venue}</dd>
        <dt>Spots</dt>
        <dd>
          <EventStatus event={event} />
        </dd>
      </dl>

      <p>{event.description}</p>

      {event.canRegister ? (
        <Link className="button" to={`/events/${event.id}/register`}>
          Register
        </Link>
      ) : (
        <button className="button" type="button" disabled>
          Register
        </button>
      )}
    </>
  )
}
