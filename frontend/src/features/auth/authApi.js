import { redirect } from 'react-router'
import { ApiError, api } from '../../shared/api.js'
import { clearSession, getSession } from '../../shared/session.js'

export const signIn = (username, password) => api.post('/api/auth/login', { username, password })

export const SIGN_IN_PATH = '/staff/sign-in'

/**
 * Loader for every staff page: no session means "go to the sign-in page".
 * (The server checks the token again on every request; this just saves a pointless round trip.)
 */
export function requireStaff() {
  const session = getSession()
  if (!session) throw redirect(SIGN_IN_PATH)
  return session
}

/** Loader for the sign-in page: someone already signed in goes straight to the staff area. */
export function skipIfSignedIn() {
  if (getSession()) throw redirect('/staff')
  return null
}

export const isUnauthorized = (err) => err instanceof ApiError && err.status === 401

/**
 * Calls a staff endpoint (the token is added by the api client). If the server says the token is
 * no longer good (expired, or never valid), the session is cleared and the user is sent to sign in again.
 */
export async function staffGet(path) {
  requireStaff()
  try {
    return await api.get(path)
  } catch (err) {
    if (isUnauthorized(err)) {
      clearSession()
      throw redirect(SIGN_IN_PATH)
    }
    throw err
  }
}

/**
 * For staff actions started from a button (not a page load). A page load can redirect from its
 * loader, but a button handler can't, so on an expired sign-in this clears the session and
 * rethrows the error: the page checks isUnauthorized(err) and navigates to the sign-in page.
 */
export async function staffPost(path, body) {
  requireStaff()
  try {
    return await api.post(path, body)
  } catch (err) {
    if (isUnauthorized(err)) clearSession()
    throw err
  }
}
