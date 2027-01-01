import type { Seat } from '../types/seat'

type Props = {
  seats: Seat[]
  selectedIds: number[]
  onToggle: (seatId: number) => void
}

// Turns [A1, A2, B1] into { A: [A1, A2], B: [B1] }
function groupByRow(seats: Seat[]) {
  const rows: Record<string, Seat[]> = {}
  for (const seat of seats) {
    const row = seat.seatNo.charAt(0)
    rows[row] ??= []
    rows[row].push(seat)
  }
  return rows
}

export function SeatMap({ seats, selectedIds, onToggle }: Props) {
  const rows = groupByRow(seats)

  return (
    <div className="seat-map">
      <div className="screen">Stage</div>
      {Object.entries(rows).map(([row, rowSeats]) => (
        <div className="seat-row" key={row}>
          <span className="row-label">{row}</span>
          {rowSeats.map((seat) => {
            const selected = selectedIds.includes(seat.id)
            const colour = selected ? 'selected' : seat.status.toLowerCase()

            return (
              <button
                key={seat.id}
                type="button"
                className={`seat ${colour}`}
                disabled={seat.status !== 'AVAILABLE'}
                aria-pressed={selected}
                aria-label={`Seat ${seat.seatNo}, ₹${seat.price}, ${colour}`}
                onClick={() => onToggle(seat.id)}
              >
                {seat.seatNo.slice(1)}
              </button>
            )
          })}
        </div>
      ))}
    </div>
  )
}
