CREATE TABLE bookings (
    id              BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    user_id         BIGINT         NOT NULL REFERENCES users (id),
    event_id        BIGINT         NOT NULL REFERENCES events (id),
    status          VARCHAR(20)    NOT NULL DEFAULT 'PENDING'
                    CHECK (status IN ('PENDING', 'CONFIRMED', 'EXPIRED', 'CANCELLED')),
    total_amount    NUMERIC(10, 2) NOT NULL CHECK (total_amount >= 0),
    hold_expires_at TIMESTAMPTZ    NOT NULL,
    created_at      TIMESTAMPTZ    NOT NULL DEFAULT now(),
    updated_at      TIMESTAMPTZ    NOT NULL DEFAULT now()
);

CREATE INDEX idx_bookings_user ON bookings (user_id, created_at DESC);
CREATE INDEX idx_bookings_expiry ON bookings (hold_expires_at) WHERE status = 'PENDING';

CREATE TABLE booking_seats (
    booking_id   BIGINT         NOT NULL REFERENCES bookings (id),
    show_seat_id BIGINT         NOT NULL REFERENCES show_seats (id),
    price        NUMERIC(10, 2) NOT NULL CHECK (price >= 0),
    PRIMARY KEY (booking_id, show_seat_id)
);

CREATE INDEX idx_booking_seats_seat ON booking_seats (show_seat_id);

-- The booking that currently holds or owns the seat
ALTER TABLE show_seats ADD COLUMN booking_id BIGINT REFERENCES bookings (id);
ALTER TABLE show_seats ADD CONSTRAINT chk_seat_has_booking
    CHECK ((status = 'AVAILABLE') = (booking_id IS NULL));

CREATE INDEX idx_show_seats_booking ON show_seats (booking_id);