import { useEffect, useState } from 'react'
import { getEvents } from '../api/eventApi'
import { EventCard } from '../components/EventCard'
import type { EventSummary } from '../types/event'

export function EventsPage() {
  const [events, setEvents] = useState<EventSummary[]>([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  useEffect(() => {
    getEvents()
      .then((data) => setEvents(data))
      .catch((err: Error) => setError(err.message))
      .finally(() => setLoading(false))
  }, [])

  if (loading) return <p className="message">Loading events...</p>
  if (error) return <p className="message">Could not load events: {error}</p>

  return (
    <main className="page">
      <h1>Upcoming events</h1>
      <div className="grid">
        {events.map((event) => (
          <EventCard key={event.id} event={event} />
        ))}
      </div>
    </main>
  )
}