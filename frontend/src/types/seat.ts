export type SeatStatus = 'AVAILABLE' | 'HELD' | 'BOOKED'

export type Seat = {
  id: number
  seatNo: string
  price: number
  status: SeatStatus
}
