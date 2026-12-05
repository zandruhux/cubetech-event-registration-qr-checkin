import { useLoaderData } from 'react-router'

// The staff area. The check-in screen and attendee list are added to this page as they are built.
export default function StaffHomePage() {
  const staff = useLoaderData()

  return (
    <>
      <h1>Staff area</h1>
      <p>
        Signed in as <strong>{staff.fullName}</strong> ({staff.username}).
      </p>
      <p className="hint">Check-in and the attendee list will appear here.</p>
    </>
  )
}
