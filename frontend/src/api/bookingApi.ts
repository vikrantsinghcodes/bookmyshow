import type { Booking } from '../types/booking'

export async function createBooking(eventId: number, seatIds: number[]): Promise<Booking> {
  const response = await fetch('/api/bookings', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ eventId, seatIds }),
  })

  if (response.status === 409) {
    throw new Error('Someone else just took one of these seats. Please choose again.')
  }
  if (!response.ok) {
    throw new Error(`Booking failed. Server returned ${response.status}`)
  }

  return response.json()
}
