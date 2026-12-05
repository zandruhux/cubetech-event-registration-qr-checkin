import { useState } from 'react'
import { Link, useLocation } from 'react-router'
import { ApiError } from '../../shared/api.js'
import Field from '../registration/Field.jsx'
import TicketCard from './TicketCard.jsx'
import { lookupTicket } from './ticketsApi.js'

export default function TicketPage() {
  // Right after registering we arrive here with the ticket already in hand.
  const location = useLocation()
  const [ticket, setTicket] = useState(location.state?.ticket ?? null)

  const [values, setValues] = useState({ ticketCode: '', contact: '' })
  const [errors, setErrors] = useState({})
  const [formError, setFormError] = useState('')
  const [submitting, setSubmitting] = useState(false)

  if (ticket) {
    return (
      <>
        <h1>Your ticket</h1>
        <TicketCard ticket={ticket} />
        <p className="hint">Show this QR code at the entrance. Keep your ticket code safe.</p>
        <p>
          <Link to="/">← Back to events</Link>
        </p>
      </>
    )
  }

  const change = (field) => (e) => setValues({ ...values, [field]: e.target.value })

  async function submit(e) {
    e.preventDefault()
    setFormError('')

    const found = {}
    if (!values.ticketCode.trim()) found.ticketCode = 'Ticket code is required.'
    if (!values.contact.trim()) found.contact = 'Email or mobile number is required.'
    setErrors(found)
    if (Object.keys(found).length > 0) return

    setSubmitting(true)
    try {
      setTicket(await lookupTicket(values.ticketCode, values.contact))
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
      <h1>Find my ticket</h1>
      <p>Enter your ticket code and the email or mobile number you registered with.</p>

      <form onSubmit={submit} noValidate className="form">
        {formError && <p className="alert" role="alert">{formError}</p>}

        <Field
          label="Ticket code"
          name="ticketCode"
          autoComplete="off"
          autoCapitalize="characters"
          spellCheck={false}
          placeholder="TKT-XXXX-XXXX-XXXX"
          value={values.ticketCode}
          onChange={change('ticketCode')}
          error={errors.ticketCode}
        />
        <Field
          label="Email or mobile number"
          name="contact"
          autoComplete="email"
          value={values.contact}
          onChange={change('contact')}
          error={errors.contact}
        />

        <button className="button" type="submit" disabled={submitting}>
          {submitting ? 'Looking…' : 'Find my ticket'}
        </button>
      </form>
    </>
  )
}
