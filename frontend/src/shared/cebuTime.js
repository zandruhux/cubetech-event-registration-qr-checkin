// Every date and time on screen is shown in Cebu time, whatever the viewer's device is set to.
const CEBU = 'Asia/Manila'

const dateFormat = new Intl.DateTimeFormat('en-US', {
  timeZone: CEBU,
  weekday: 'short',
  month: 'short',
  day: 'numeric',
  year: 'numeric',
})

const timeFormat = new Intl.DateTimeFormat('en-US', {
  timeZone: CEBU,
  hour: 'numeric',
  minute: '2-digit',
  hour12: true,
})

/** "Sat, Dec 19, 2026" */
export const formatDate = (iso) => dateFormat.format(new Date(iso))

/** "1:00 PM" */
export const formatTime = (iso) => timeFormat.format(new Date(iso))

/** "1:00 PM – 5:00 PM" */
export const formatTimeRange = (startIso, endIso) => `${formatTime(startIso)} – ${formatTime(endIso)}`
