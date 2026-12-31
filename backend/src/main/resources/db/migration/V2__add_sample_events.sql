INSERT INTO events (name, venue, starts_at) VALUES
    ('Indie Music Night', 'City Arena, Bengaluru', '2027-03-06 19:00+05:30'),
    ('Stand-up Comedy Special', 'Town Hall, Mumbai', '2027-03-13 20:00+05:30');

-- 5 rows (A-E) x 10 seats for every event
INSERT INTO show_seats (event_id, seat_no, price)
SELECT e.id, r || n, CASE WHEN r IN ('A', 'B') THEN 999.00 ELSE 499.00 END
FROM events e
CROSS JOIN unnest(ARRAY['A', 'B', 'C', 'D', 'E']) AS r
CROSS JOIN generate_series(1, 10) AS n;