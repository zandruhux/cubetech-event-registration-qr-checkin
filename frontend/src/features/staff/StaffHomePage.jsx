import { Link, useLoaderData } from 'react-router'

// The staff area. Each staff screen gets a link here as it is built.
export default function StaffHomePage() {
  const staff = useLoaderData()

  return (
    <>
      <h1>Staff area</h1>
      <p>
        Signed in as <strong>{staff.fullName}</strong> ({staff.username}).
      </p>
      <ul className="menu">
        <li>
          <Link to="/staff/check-in">Check in attendees</Link>
        </li>
      </ul>
    </>
  )
}
