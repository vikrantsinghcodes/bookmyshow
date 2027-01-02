export type Booking = {
  id: number
  eventId: number
  status: 'PENDING' | 'CONFIRMED' | 'EXPIRED' | 'CANCELLED'
  seats: string[]
  totalAmount: number
  holdExpiresAt: string
}
