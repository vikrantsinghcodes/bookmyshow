CREATE TABLE events (
    id        BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name      VARCHAR(200) NOT NULL,
    venue     VARCHAR(200) NOT NULL,
    starts_at TIMESTAMPTZ  NOT NULL
);

CREATE TABLE show_seats (
    id       BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    event_id BIGINT         NOT NULL REFERENCES events (id),
    seat_no  VARCHAR(10)    NOT NULL,
    price    NUMERIC(10, 2) NOT NULL CHECK (price >= 0),
    status   VARCHAR(20)    NOT NULL DEFAULT 'AVAILABLE'
             CHECK (status IN ('AVAILABLE', 'HELD', 'BOOKED')),
    UNIQUE (event_id, seat_no)
);