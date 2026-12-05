import { Link, isRouteErrorResponse, useRouteError } from 'react-router'
import { ApiError } from './api.js'

// Shown for unknown URLs, failed page loads (e.g. an event that doesn't exist) and crashes.
export default function ErrorPage() {
  const error = useRouteError()
  const status = error instanceof ApiError || isRouteErrorResponse(error) ? error.status : undefined
  const notFound = !error || status === 404

  let message = 'Please refresh the page or try again later.'
  if (error instanceof ApiError) message = error.message
  else if (notFound) message = 'The page you are looking for does not exist.'

  return (
    <>
      <h1>{notFound ? 'Not found' : 'Something went wrong'}</h1>
      <p>{message}</p>
      <Link to="/">Back to events</Link>
    </>
  )
}
