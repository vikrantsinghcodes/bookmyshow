import type { Seat } from '../types/seat'

export async function getSeats(eventId: number): Promise<Seat[]> {
  const response = await fetch(`/api/events/${eventId}/seats`)

  if (response.status === 404) {
    throw new Error('Event not found')
  }
  if (!response.ok) {
    throw new Error(`Server returned ${response.status}`)
  }

  return response.json()
}
