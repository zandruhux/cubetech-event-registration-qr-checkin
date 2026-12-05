import { staffGet } from '../auth/authApi.js'

// Asks the server who is signed in. This also proves the saved token is still accepted.
export const loadStaffProfile = () => staffGet('/api/staff/me')
