import { Link, useLoaderData } from 'react-router'
import { formatDate, formatTimeRange } from '../../shared/cebuTime.js'
import EventStatus from './EventStatus.jsx'

export default function EventListPage() {
  const events = useLoaderData()

  return (
    <>
      <h1>Upcoming events</h1>

      {events.length === 0 ? (
        <p>No upcoming events right now. Please check back soon.</p>
      ) : (
        <ul className="event-list">
          {events.map((event) => (
            <li key={event.id} className="card">
              <h2>
                <Link to={`/events/${event.id}`}>{event.title}</Link>
              </h2>
              <p>
                {formatDate(event.startsAt)} · {formatTimeRange(event.startsAt, event.endsAt)}
              </p>
              <p>{event.venue}</p>
              <EventStatus event={event} />
            </li>
          ))}
        </ul>
      )}
    </>
  )
}
