import { formatTime } from '../../shared/cebuTime.js'

// Every result has words, an icon AND a colour, so it never relies on colour alone.
const LOOKS = {
  CHECKED_IN: { tone: 'success', icon: '✓' },
  ALREADY_CHECKED_IN: { tone: 'warning', icon: '!' },
  WAITLISTED: { tone: 'error', icon: '✕' },
  CANCELLED: { tone: 'error', icon: '✕' },
  INVALID: { tone: 'error', icon: '✕' },
}

export default function CheckInResult({ result }) {
  const { tone, icon } = LOOKS[result.result]

  return (
    <div className={`result result-${tone}`} role="status">
      <p className="result-title">
        <span aria-hidden="true">{icon}</span> {result.message}
      </p>
      {result.fullName && <p className="result-name">{result.fullName}</p>}
      {result.result === 'CHECKED_IN' && <p>Checked in at {formatTime(result.checkedInAt)}</p>}
      {result.result === 'ALREADY_CHECKED_IN' && (
        <p>First checked in at {formatTime(result.checkedInAt)}</p>
      )}
    </div>
  )
}
