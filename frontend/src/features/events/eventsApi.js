import { api } from '../../shared/api.js'

// Route loaders: the router fetches the data before showing the page.
export const loadEvents = () => api.get('/api/events')

export const loadEvent = ({ params }) => api.get(`/api/events/${params.eventId}`)
