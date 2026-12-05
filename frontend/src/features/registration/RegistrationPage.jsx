import { useState } from 'react'
import { Link, useLoaderData } from 'react-router'
import { ApiError } from '../../shared/api.js'
import { formatDate, formatTimeRange } from '../../shared/cebuTime.js'
import Field from './Field.jsx'
import { registerForEvent } from './registrationApi.js'
import { validateRegistration } from './validateRegistration.js'

export default function RegistrationPage() {
  const event = useLoaderData()

  const [values, setValues] = useState({ fullName: '', email: '', mobile: '' })
  const [errors, setErrors] = useState({})
  const [formError, setFormError] = useState('')
  const [submitting, setSubmitting] = useState(false)
  const [ticket, setTicket] = useState(null)

  if (ticket) return <Registered ticket={ticket} />

  if (!event.canRegister) {
    return (
      <>
        <h1>Registration closed</h1>
        <p>{event.ended ? 'This event has ended.' : 'Sorry, this event is full.'}</p>
        <Link to={`/events/${event.id}`}>← Back to {event.title}</Link>
      </>
    )
  }

  const change = (field) => (e) => {
    // Mobile numbers: digits only, so typing a space or dash can't cause an error.
    const value = field === 'mobile' ? e.target.value.replace(/\D/g, '') : e.target.value
    setValues({ ...values, [field]: value })
  }

  async function submit(e) {
    e.preventDefault()
    setFormError('')

    const found = validateRegistration(values)
    setErrors(found)
    if (Object.keys(found).length > 0) return

    setSubmitting(true)
    try {
      setTicket(await registerForEvent(event.id, values))
    } catch (err) {
      if (err instanceof ApiError && Object.keys(err.fieldErrors).length > 0) {
        setErrors(err.fieldErrors)
      } else {
        setFormError(err instanceof ApiError ? err.message : 'Something went wrong. Please try again.')
      }
    } finally {
      setSubmitting(false)
    }
  }

  return (
    <>
      <p>
        <Link to={`/events/${event.id}`}>← Back to event</Link>
      </p>
      <h1>Register</h1>
      <p>
        <strong>{event.title}</strong>
        <br />
        {formatDate(event.startsAt)} · {formatTimeRange(event.startsAt, event.endsAt)}
        <br />
        {event.venue}
      </p>

      <form onSubmit={submit} noValidate className="form">
        {formError && <p className="alert" role="alert">{formError}</p>}

        <Field
          label="Full name"
          name="fullName"
          autoComplete="name"
          value={values.fullName}
          onChange={change('fullName')}
          error={errors.fullName}
        />
        <Field
          label="Email"
          name="email"
          type="email"
          autoComplete="email"
          value={values.email}
          onChange={change('email')}
          error={errors.email}
        />
        <Field
          label="Mobile number"
          name="mobile"
          type="tel"
          inputMode="numeric"
          autoComplete="tel"
          maxLength={11}
          hint="11 digits, starting with 09. Example: 09171234567"
          value={values.mobile}
          onChange={change('mobile')}
          error={errors.mobile}
        />

        <button className="button" type="submit" disabled={submitting}>
          {submitting ? 'Registering…' : 'Register'}
        </button>
      </form>
    </>
  )
}

// Shown right after registering. The full ticket page (with the QR code) comes next.
function Registered({ ticket }) {
  return (
    <>
      <h1>You're registered!</h1>
      <p>
        Thank you, {ticket.fullName}. You are registered for <strong>{ticket.eventTitle}</strong>.
      </p>
      <p>
        {formatDate(ticket.startsAt)} · {formatTimeRange(ticket.startsAt, ticket.endsAt)}
        <br />
        {ticket.venue}
      </p>

      <p>Your ticket code:</p>
      <p className="ticket-code">{ticket.ticketCode}</p>
      <p className="hint">Keep this code. You will need it, with your email, to find your ticket again.</p>

      <Link to="/">← Back to events</Link>
    </>
  )
}
