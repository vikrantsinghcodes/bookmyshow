import { Link } from 'react-router'
import type { EventSummary } from '../types/event'

type Props = {
  event: EventSummary
}

export function EventCard({ event }: Props) {
  const date = new Date(event.startsAt).toLocaleString('en-IN', {
    dateStyle: 'medium',
    timeStyle: 'short',
  })

  return (
    <Link to={`/events/${event.id}/seats`} className="card">
      <h2>{event.name}</h2>
      <p>{event.venue}</p>
      <p>{date}</p>
    </Link>
  )
}
