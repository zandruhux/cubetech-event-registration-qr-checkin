import { createBrowserRouter } from 'react-router'
import Layout from './shared/Layout.jsx'
import LoadingPage from './shared/LoadingPage.jsx'
import ErrorPage from './shared/ErrorPage.jsx'
import EventListPage from './features/events/EventListPage.jsx'
import EventDetailsPage from './features/events/EventDetailsPage.jsx'
import { loadEvent, loadEvents } from './features/events/eventsApi.js'
import RegistrationPage from './features/registration/RegistrationPage.jsx'
import TicketPage from './features/tickets/TicketPage.jsx'
import SignInPage from './features/auth/SignInPage.jsx'
import { skipIfSignedIn } from './features/auth/authApi.js'
import StaffHomePage from './features/staff/StaffHomePage.jsx'
import { loadStaffProfile } from './features/staff/staffApi.js'
import CheckInPage from './features/checkin/CheckInPage.jsx'
import { loadTodaysEvents } from './features/checkin/checkInApi.js'

// Every page lives in its feature folder; each new feature adds its routes here.
export const router = createBrowserRouter([
  {
    path: '/',
    Component: Layout,
    HydrateFallback: LoadingPage,
    children: [
      {
        // Errors show inside the layout, so the header stays visible.
        ErrorBoundary: ErrorPage,
        children: [
          { index: true, loader: loadEvents, Component: EventListPage },
          { path: 'events/:eventId', loader: loadEvent, Component: EventDetailsPage },
          { path: 'events/:eventId/register', loader: loadEvent, Component: RegistrationPage },
          { path: 'tickets', Component: TicketPage },
          { path: 'staff/sign-in', loader: skipIfSignedIn, Component: SignInPage },
          { path: 'staff', loader: loadStaffProfile, Component: StaffHomePage },
          { path: 'staff/check-in', loader: loadTodaysEvents, Component: CheckInPage },
          { path: '*', Component: ErrorPage },
        ],
      },
    ],
  },
])
