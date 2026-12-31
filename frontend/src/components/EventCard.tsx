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
    <article className="card">
      <h2>{event.name}</h2>
      <p>{event.venue}</p>
      <p>{date}</p>
    </article>
  )
}