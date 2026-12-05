import { api } from '../../shared/api.js'

export const lookupTicket = (ticketCode, contact) =>
  api.post('/api/tickets/lookup', { ticketCode, contact })
