import { staffGet, staffPost } from '../auth/authApi.js'

// Route loader. Check-in only works on the day of the event, so only today's events are offered.
export async function loadTodaysEvents() {
  const events = await staffGet('/api/staff/events')
  return events.filter((event) => event.today)
}

export const submitCheckIn = (eventId, ticketCode) =>
  staffPost(`/api/staff/events/${eventId}/check-ins`, { ticketCode })
