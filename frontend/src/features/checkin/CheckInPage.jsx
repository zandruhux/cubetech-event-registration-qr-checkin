import { useRef, useState } from 'react'
import { Link, useLoaderData, useNavigate } from 'react-router'
import { ApiError } from '../../shared/api.js'
import { formatTimeRange } from '../../shared/cebuTime.js'
import { SIGN_IN_PATH, isUnauthorized } from '../auth/authApi.js'
import Field from '../registration/Field.jsx'
import CheckInResult from './CheckInResult.jsx'
import { submitCheckIn } from './checkInApi.js'

export default function CheckInPage() {
  const events = useLoaderData() // today's events
  const navigate = useNavigate()
  const codeInput = useRef(null)

  const [eventId, setEventId] = useState(events.length === 1 ? String(events[0].id) : '')
  const [ticketCode, setTicketCode] = useState('')
  const [errors, setErrors] = useState({})
  const [formError, setFormError] = useState('')
  const [result, setResult] = useState(null)
  const [scanCount, setScanCount] = useState(0) // a new key per scan, so each result is announced again
  const [submitting, setSubmitting] = useState(false)

  if (events.length === 0) {
    return (
      <>
        <h1>Check in</h1>
        <p>No events are happening today. Check-in only opens on the day of the event.</p>
        <Link to="/staff">← Back to staff area</Link>
      </>
    )
  }

  async function submit(e) {
    e.preventDefault()
    setFormError('')

    const found = {}
    if (!eventId) found.eventId = 'Choose an event.'
    if (!ticketCode.trim()) found.ticketCode = 'Ticket code is required.'
    setErrors(found)
    if (Object.keys(found).length > 0) return

    setSubmitting(true)
    try {
      setResult(await submitCheckIn(eventId, ticketCode))
      setScanCount((count) => count + 1)
      setTicketCode('') // ready for the next ticket
    } catch (err) {
      if (isUnauthorized(err)) {
        navigate(SIGN_IN_PATH)
        return
      }
      setResult(null)
      setFormError(err instanceof ApiError ? err.message : 'Something went wrong. Please try again.')
    } finally {
      setSubmitting(false)
      codeInput.current?.focus()
    }
  }

  return (
    <>
      <h1>Check in</h1>

      <form onSubmit={submit} noValidate className="form">
        {formError && <p className="alert" role="alert">{formError}</p>}

        <div className="field">
          <label htmlFor="event">Event</label>
          <select
            id="event"
            value={eventId}
            onChange={(e) => setEventId(e.target.value)}
            aria-invalid={errors.eventId ? 'true' : undefined}
          >
            <option value="">Choose an event</option>
            {events.map((event) => (
              <option key={event.id} value={event.id}>
                {event.title} ({formatTimeRange(event.startsAt, event.endsAt)})
              </option>
            ))}
          </select>
          {errors.eventId && <p className="field-error">{errors.eventId}</p>}
        </div>

        <Field
          label="Ticket code"
          name="ticketCode"
          ref={codeInput}
          autoFocus
          autoComplete="off"
          autoCapitalize="characters"
          spellCheck={false}
          placeholder="TKT-XXXX-XXXX-XXXX"
          value={ticketCode}
          onChange={(e) => setTicketCode(e.target.value)}
          error={errors.ticketCode}
        />

        <button className="button" type="submit" disabled={submitting}>
          {submitting ? 'Checking…' : 'Check in'}
        </button>
      </form>

      {result && <CheckInResult key={scanCount} result={result} />}
    </>
  )
}
