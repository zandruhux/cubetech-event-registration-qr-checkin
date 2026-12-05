// Same rules as the server (the server checks again, so these only save a round trip).
const EMAIL_PATTERN = /^[^@\s]+@[^@\s]+\.[^@\s]+$/
const MOBILE_PATTERN = /^09\d{9}$/

/** Returns an object with one message per invalid field. Empty object = all good. */
export function validateRegistration({ fullName, email, mobile }) {
  const errors = {}

  if (!fullName.trim()) errors.fullName = 'Full name is required.'
  else if (fullName.trim().length > 100) errors.fullName = 'Full name must be 100 characters or fewer.'

  if (!email.trim()) errors.email = 'Email is required.'
  else if (!EMAIL_PATTERN.test(email.trim())) errors.email = 'Enter a valid email address.'

  if (!mobile.trim()) errors.mobile = 'Mobile number is required.'
  else if (!MOBILE_PATTERN.test(mobile.trim())) errors.mobile = 'Enter an 11-digit mobile number starting with 09.'

  return errors
}
