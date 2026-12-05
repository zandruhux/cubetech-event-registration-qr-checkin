import { QRCodeSVG } from 'qrcode.react'
import { formatDate, formatTimeRange } from '../../shared/cebuTime.js'

const STATUS_LABELS = {
  CONFIRMED: 'Confirmed',
  CHECKED_IN: 'Checked in',
  WAITLISTED: 'On waitlist — not confirmed',
  CANCELLED: 'Cancelled',
}

// Only people who hold a valid seat get a QR code.
const HAS_QR = ['CONFIRMED', 'CHECKED_IN']

export default function TicketCard({ ticket }) {
  return (
    <article className="ticket" aria-label="Your ticket">
      <p className={`status status-${ticket.status.toLowerCase()}`}>
        {STATUS_LABELS[ticket.status] ?? ticket.status}
      </p>

      <h2>{ticket.eventTitle}</h2>
      <p>
        {formatDate(ticket.startsAt)}
        <br />
        {formatTimeRange(ticket.startsAt, ticket.endsAt)}
        <br />
        {ticket.venue}
      </p>
      <p>
        <strong>{ticket.fullName}</strong>
      </p>

      {HAS_QR.includes(ticket.status) && (
        <div className="qr">
          <QRCodeSVG
            value={ticket.ticketCode}
            size={220}
            level="M"
            marginSize={4}
            bgColor="#ffffff"
            fgColor="#000000"
            title={`QR code for ticket ${ticket.ticketCode}`}
          />
        </div>
      )}

      <p className="ticket-code">{ticket.ticketCode}</p>
      {ticket.status === 'WAITLISTED' && (
        <p className="hint">You'll get a QR code if a seat opens up.</p>
      )}
    </article>
  )
}
