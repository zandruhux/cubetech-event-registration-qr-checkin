// The signed-in staff member, kept in sessionStorage: it is cleared when the tab is closed.
// Storage can be blocked by the browser, so every access is wrapped.
const KEY = 'staff-session'

export function getSession() {
  try {
    const session = JSON.parse(sessionStorage.getItem(KEY))
    if (!session?.token) return null
    if (new Date(session.expiresAt) <= new Date()) {
      clearSession()
      return null
    }
    return session
  } catch {
    return null
  }
}

export function saveSession({ token, expiresAt, username, fullName, role }) {
  try {
    sessionStorage.setItem(KEY, JSON.stringify({ token, expiresAt, username, fullName, role }))
  } catch {
    // Without storage the staff member just has to sign in again on the next page load.
  }
}

export function clearSession() {
  try {
    sessionStorage.removeItem(KEY)
  } catch {
    // nothing to clear
  }
}
