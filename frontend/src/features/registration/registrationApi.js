import { api } from '../../shared/api.js'

export const registerForEvent = (eventId, values) =>
  api.post(`/api/events/${eventId}/registrations`, values)
