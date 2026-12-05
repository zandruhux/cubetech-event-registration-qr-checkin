import axios from 'axios'
import { getSession } from './session.js'

/**
 * Thrown for any failed request. `message` is safe to show the user;
 * `fieldErrors` maps form field names to messages (from server validation).
 */
export class ApiError extends Error {
  constructor(status, message, fieldErrors = {}) {
    super(message)
    this.status = status
    this.fieldErrors = fieldErrors
  }
}

// The free Render server can take about a minute to wake up, so the timeout is generous.
export const api = axios.create({
  baseURL: import.meta.env.VITE_API_URL ?? 'http://localhost:8080',
  timeout: 90_000,
})

// Staff calls carry the saved sign-in token automatically. Public calls never do:
// the server rejects an expired token even on a public page.
api.interceptors.request.use((config) => {
  if (config.url?.startsWith('/api/staff')) {
    const session = getSession()
    if (session) config.headers.Authorization = `Bearer ${session.token}`
  }
  return config
})

// Success: hand back just the JSON body (null when there is none).
// Failure: turn every kind of axios error into our own ApiError.
api.interceptors.response.use(
  (response) => (response.status === 204 ? null : response.data),
  (error) => {
    if (axios.isCancel(error)) return Promise.reject(error)

    if (error.response) {
      const { status, data } = error.response
      return Promise.reject(
        new ApiError(
          status,
          data?.detail ?? 'Something went wrong. Please try again.',
          data?.errors ?? {},
        ),
      )
    }

    const message =
      error.code === 'ECONNABORTED'
        ? 'The server took too long to respond. Please try again.'
        : 'Cannot reach the server. Check your connection and try again.'
    return Promise.reject(new ApiError(0, message))
  },
)
