import { useEffect, useState } from 'react'
import { Link, useParams } from 'react-router'
import { createBooking } from '../api/bookingApi'
import { getEvents } from '../api/eventApi'
import { getSeats } from '../api/seatApi'
import { SeatMap } from '../components/SeatMap'
import type { Booking } from '../types/booking'
import type { EventSummary } from '../types/event'
import type { Seat } from '../types/seat'

export function SeatsPage() {
  // Reads the 1 from /events/1/seats
  const eventId = Number(useParams().eventId)

  const [event, setEvent] = useState<EventSummary>()
  const [seats, setSeats] = useState<Seat[]>([])
  const [selectedIds, setSelectedIds] = useState<number[]>([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [booking, setBooking] = useState<Booking>()
  const [bookingError, setBookingError] = useState('')
  const [submitting, setSubmitting] = useState(false)

  useEffect(() => {
    // Runs both API calls at the same time and waits for both
    Promise.all([getEvents(), getSeats(eventId)])
      .then(([events, seatList]) => {
        setEvent(events.find((e) => e.id === eventId))
        setSeats(seatList)
      })
      .catch((err: Error) => setError(err.message))
      .finally(() => setLoading(false))
  }, [eventId])

  function toggleSeat(seatId: number) {
    setSelectedIds((current) =>
      current.includes(seatId)
        ? current.filter((id) => id !== seatId)
        : [...current, seatId],
    )
  }

  async function handleBook() {
    setSubmitting(true)
    setBookingError('')
    try {
      setBooking(await createBooking(eventId, selectedIds))
    } catch (err) {
      setBookingError((err as Error).message)
    }

    // Success or failure, seats may have changed, so load them again
    setSelectedIds([])
    await getSeats(eventId).then(setSeats).catch(() => {})
    setSubmitting(false)
  }

  if (loading) return <p className="message">Loading seats...</p>
  if (error) {
    return (
      <p className="message">
        Could not load seats: {error}. <Link to="/">Back to events</Link>
      </p>
    )
  }

  const selectedSeats = seats.filter((seat) => selectedIds.includes(seat.id))
  const total = selectedSeats.reduce((sum, seat) => sum + seat.price, 0)

  return (
    <main className="page">
      <Link to="/">← All events</Link>
      <h1>{event?.name}</h1>
      <p>{event?.venue}</p>

      <SeatMap seats={seats} selectedIds={selectedIds} onToggle={toggleSeat} />

      <ul className="legend">
        <li><span className="seat available" /> Available</li>
        <li><span className="seat selected" /> Selected</li>
        <li><span className="seat held" /> On hold</li>
        <li><span className="seat booked" /> Booked</li>
      </ul>

      <p className="summary" aria-live="polite">
        {selectedSeats.length === 0
          ? 'Select a seat to continue'
          : `${selectedSeats.map((seat) => seat.seatNo).join(', ')} · Total ₹${total.toLocaleString('en-IN')}`}
      </p>

      <button
        type="button"
        className="book-button"
        disabled={selectedSeats.length === 0 || submitting}
        onClick={handleBook}
      >
        {submitting ? 'Booking...' : 'Book seats'}
      </button>

      {bookingError && <p className="error" role="alert">{bookingError}</p>}
      {booking && !bookingError && (
        <p className="success" role="status">
          Booking #{booking.id}: {booking.seats.join(', ')} held until{' '}
          {new Date(booking.holdExpiresAt).toLocaleTimeString('en-IN', { timeStyle: 'short' })}
        </p>
      )}
    </main>
  )
}
