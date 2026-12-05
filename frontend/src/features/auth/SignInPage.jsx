import { useState } from 'react'
import { useNavigate } from 'react-router'
import { ApiError } from '../../shared/api.js'
import { saveSession } from '../../shared/session.js'
import Field from '../registration/Field.jsx'
import { signIn } from './authApi.js'

export default function SignInPage() {
  const navigate = useNavigate()

  const [values, setValues] = useState({ username: '', password: '' })
  const [errors, setErrors] = useState({})
  const [formError, setFormError] = useState('')
  const [submitting, setSubmitting] = useState(false)

  const change = (field) => (e) => setValues({ ...values, [field]: e.target.value })

  async function submit(e) {
    e.preventDefault()
    setFormError('')

    const found = {}
    if (!values.username.trim()) found.username = 'Username is required.'
    if (!values.password) found.password = 'Password is required.'
    setErrors(found)
    if (Object.keys(found).length > 0) return

    setSubmitting(true)
    try {
      saveSession(await signIn(values.username, values.password))
      navigate('/staff', { replace: true })
    } catch (err) {
      if (err instanceof ApiError && Object.keys(err.fieldErrors).length > 0) {
        setErrors(err.fieldErrors)
      } else {
        setFormError(err instanceof ApiError ? err.message : 'Something went wrong. Please try again.')
      }
      // A wrong password is cleared so it can be retyped; the username stays.
      setValues((current) => ({ ...current, password: '' }))
    } finally {
      setSubmitting(false)
    }
  }

  return (
    <>
      <h1>Staff sign in</h1>
      <p>For event staff only. Attendees don't need to sign in.</p>

      <form onSubmit={submit} noValidate className="form">
        {formError && <p className="alert" role="alert">{formError}</p>}

        <Field
          label="Username"
          name="username"
          autoComplete="username"
          autoCapitalize="none"
          spellCheck={false}
          value={values.username}
          onChange={change('username')}
          error={errors.username}
        />
        <Field
          label="Password"
          name="password"
          type="password"
          autoComplete="current-password"
          value={values.password}
          onChange={change('password')}
          error={errors.password}
        />

        <button className="button" type="submit" disabled={submitting}>
          {submitting ? 'Signing in…' : 'Sign in'}
        </button>
      </form>
    </>
  )
}
