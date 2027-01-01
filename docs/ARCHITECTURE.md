# BookMyShow: architecture and table design

This is the plan we follow. Change it when a decision changes, in the same commit as the code.

## 1. What we are building

A user browses events, picks seats, pays, and gets a ticket.

Two rules must always hold:

1. **A seat is never sold twice.**
2. **A user is never charged without getting the seats or a refund.**

Out of scope for now: reviews, coupons, recommendations and an admin dashboard. An event is one show at one venue. If we later need many shows per movie, we add `venues` and `shows` tables.

## 2. Architecture

### Now: one application

```mermaid
flowchart LR
    B[Browser] --> R[React app]
    R -->|/api| S[Spring Boot app]
    S --> P[(PostgreSQL)]
    S <-->|payments and webhooks| G[Payment provider, test mode]
```

Inside Spring Boot, a request moves in one direction:

`controller` (HTTP) → `service` (rules and transactions) → `repository` (database)

- Controllers never call repositories.
- The API returns records from `dto`, never entities.
- A service that needs another feature's data calls that feature's service. This keeps the later split into microservices possible.

### Later: microservices

```mermaid
flowchart LR
    R[React app] --> GW[API gateway]
    GW --> U[User service]
    GW --> E[Event service]
    GW --> B[Booking service]
    GW --> P[Payment service]
    U --> UD[(users)]
    E --> ED[(events)]
    B --> BD[(seats, bookings)]
    P --> PD[(payments)]
    B <--> K{{Kafka}}
    P <--> K
    K --> N[Notification service]
    E -.-> C[(Redis)]
    B -.-> C
```

| Service | Owns these tables |
|---|---|
| User | `users` |
| Event | `events` |
| Booking | `show_seats`, `bookings`, `booking_seats` |
| Payment | `payments`, `payment_webhook_events` |
| Notification | its own log of sent messages |

`show_seats` belongs to Booking, not Event, because holding a seat and creating a booking must happen in one transaction.

Each service gets its own database, so foreign keys that cross services (such as `bookings.user_id`) are dropped at that point and become plain IDs.

## 3. Tables

```mermaid
erDiagram
    users ||--o{ bookings : makes
    events ||--o{ show_seats : has
    events ||--o{ bookings : "is booked in"
    bookings ||--|{ booking_seats : contains
    show_seats ||--o{ booking_seats : "appears in"
    bookings |o--o{ show_seats : "currently holds"
    bookings ||--o{ payments : "is paid by"
```

| Table | Purpose | Migration |
|---|---|---|
| `events` | What can be booked | V1 (done) |
| `show_seats` | Every seat of every event, with its current status | V1 (done), extended in V4 |
| `users` | Login details and role | V3 |
| `bookings` | One checkout by one user | V4 |
| `booking_seats` | Seats in a booking and the price at that time | V4 |
| `payments` | Every payment attempt | V5 |
| `payment_webhook_events` | Webhooks already received, to ignore duplicates | V5 |
| `outbox_events` | Events waiting to be sent to Kafka | Kafka phase |

Add each migration only when you reach its step in section 7. Never edit one that has already run.

### V3: users

```sql
CREATE TABLE users (
    id            BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    email         VARCHAR(254) NOT NULL UNIQUE CHECK (email = lower(email)),
    password_hash VARCHAR(100) NOT NULL,
    full_name     VARCHAR(100) NOT NULL,
    role          VARCHAR(20)  NOT NULL DEFAULT 'CUSTOMER'
                  CHECK (role IN ('CUSTOMER', 'ADMIN')),
    created_at    TIMESTAMPTZ  NOT NULL DEFAULT now()
);
```

### V4: bookings

```sql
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
```

### V5: payments

```sql
CREATE TABLE payments (
    id                  BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    booking_id          BIGINT         NOT NULL REFERENCES bookings (id),
    idempotency_key     VARCHAR(100)   NOT NULL UNIQUE,
    provider            VARCHAR(20)    NOT NULL,
    provider_order_id   VARCHAR(100),
    provider_payment_id VARCHAR(100),
    amount              NUMERIC(10, 2) NOT NULL CHECK (amount > 0),
    currency            CHAR(3)        NOT NULL DEFAULT 'INR',
    status              VARCHAR(20)    NOT NULL DEFAULT 'CREATED'
                        CHECK (status IN ('CREATED', 'SUCCEEDED', 'FAILED', 'REFUND_PENDING', 'REFUNDED')),
    created_at          TIMESTAMPTZ    NOT NULL DEFAULT now(),
    updated_at          TIMESTAMPTZ    NOT NULL DEFAULT now(),
    UNIQUE (provider, provider_order_id),
    UNIQUE (provider, provider_payment_id)
);

CREATE INDEX idx_payments_booking ON payments (booking_id);

-- A booking can have many attempts, but only one can count as paid
CREATE UNIQUE INDEX uq_payments_one_success ON payments (booking_id) WHERE status = 'SUCCEEDED';

CREATE TABLE payment_webhook_events (
    provider          VARCHAR(20)  NOT NULL,
    provider_event_id VARCHAR(100) NOT NULL,
    event_type        VARCHAR(100) NOT NULL,
    payload           JSONB        NOT NULL,
    received_at       TIMESTAMPTZ  NOT NULL DEFAULT now(),
    processed_at      TIMESTAMPTZ,
    PRIMARY KEY (provider, provider_event_id)
);
```

### Kafka phase: outbox

```sql
CREATE TABLE outbox_events (
    id             UUID         PRIMARY KEY,
    aggregate_type VARCHAR(50)  NOT NULL,
    aggregate_id   BIGINT       NOT NULL,
    event_type     VARCHAR(100) NOT NULL,
    payload        JSONB        NOT NULL,
    created_at     TIMESTAMPTZ  NOT NULL DEFAULT now(),
    published_at   TIMESTAMPTZ
);

CREATE INDEX idx_outbox_unpublished ON outbox_events (created_at) WHERE published_at IS NULL;
```

### Why it is designed this way

- **`show_seats.booking_id`** says who has the seat *now*. **`booking_seats`** keeps the history, so expired bookings stay visible.
- **`booking_seats.price`** is a copy. Changing a seat's price later must not change old bookings.
- **`hold_expires_at`** lives only on `bookings`. All seats in a booking expire together, and there is one value to check.
- **Status columns have `CHECK` constraints**, so a bug in Java cannot store an invalid status.
- **Money is `NUMERIC` and `BigDecimal`**, never `double`. **Times are `TIMESTAMPTZ` and `Instant`**, stored in UTC.
- **One successful payment per booking** is enforced by a unique index, not only by Java code.

## 4. Statuses

```mermaid
stateDiagram-v2
    state "Booking" as B {
        [*] --> PENDING
        PENDING --> CONFIRMED : payment succeeded
        PENDING --> EXPIRED : 5 minutes passed
        PENDING --> CANCELLED : user cancelled
        CONFIRMED --> CANCELLED : user cancelled, refund
    }
```

| Booking becomes | Its seats become |
|---|---|
| `PENDING` | `HELD` |
| `CONFIRMED` | `BOOKED` |
| `EXPIRED` or `CANCELLED` | `AVAILABLE`, with `booking_id` cleared |

A booking and its seats always change in the **same transaction**.

A failed payment leaves the booking `PENDING`, so the user can retry until the hold expires.

## 5. Booking and payment flow

```mermaid
sequenceDiagram
    actor U as User
    participant A as Spring Boot
    participant D as PostgreSQL
    participant G as Payment provider
    U->>A: POST /api/bookings (seat ids)
    A->>D: Create PENDING booking, hold seats
    alt A seat is already taken
        A-->>U: 409 Conflict
    else All seats held
        A-->>U: 201 Created, pay within 5 minutes
        U->>A: POST /api/bookings/{id}/payments
        A->>D: Save payment as CREATED
        A->>G: Create order
        A-->>U: Checkout details
        U->>G: Pay
        G->>A: Webhook: payment succeeded
        A->>D: Confirm booking, mark seats BOOKED
    end
```

### The rules that keep it correct

1. **All seats or none.** If one seat cannot be held, the whole booking rolls back.
2. **Lock seats in ID order**, so two bookings for the same seats cannot deadlock.
3. **Confirm only if still valid.** This update must change exactly one row:

   ```sql
   UPDATE bookings SET status = 'CONFIRMED', updated_at = now()
   WHERE id = ? AND status = 'PENDING' AND hold_expires_at > now();
   ```

   If it changes no rows, the hold was lost, so the payment becomes `REFUND_PENDING`.
4. **The expiry job uses the same kind of update**, from `PENDING` to `EXPIRED`. Both lock the same booking row, so only one can win.
5. **Never call the payment provider inside a database transaction.** A slow provider would hold locks and block other users.
6. **Trust the webhook, not the browser.** Verify its signature, and store its event ID first so that a duplicate does nothing.
7. **Repeating a payment request is safe.** The same `Idempotency-Key` header returns the existing payment.

We build rule 1 without locking first, prove that it double books, and then fix it.

## 6. API

| Method and path | Login | Purpose |
|---|---|---|
| `GET /api/events` | No | List events (done) |
| `GET /api/events/{id}/seats` | No | Seat map |
| `POST /api/auth/register` | No | Create an account |
| `POST /api/auth/login` | No | Get a JWT |
| `POST /api/bookings` | Yes | Hold seats |
| `GET /api/bookings` | Yes | My bookings |
| `GET /api/bookings/{id}` | Yes | One booking and its status |
| `POST /api/bookings/{id}/cancel` | Yes | Cancel |
| `POST /api/bookings/{id}/payments` | Yes | Start a payment |
| `POST /api/webhooks/payments` | Signature | Called by the payment provider |

Common errors: `400` invalid input, `401` not logged in, `404` not found (also used for someone else's booking), `409` seat already taken or hold expired.

## 7. Build order

| Step | What we build | What you learn |
|---|---|---|
| 1 | Seats API and seat map page | JPA, REST, React |
| 2 | V3 with one test user, V4, `POST /api/bookings` without locking | Transactions |
| 3 | 100-thread test, then three locking fixes | Concurrency |
| 4 | Hold expiry job | Scheduling, race conditions |
| 5 | Register and login, replacing the test user | Spring Security, JWT |
| 6 | V5, fake payment, then a real provider in test mode | Idempotency, webhooks |
| 7 | Dockerfiles and GitHub Actions | Docker, CI |
| 8 | Redis | Caching, rate limiting, seat holds |
| 9 | Kafka and the outbox, then split out Notification and Payment | Microservices, saga |
| 10 | Kubernetes locally, then AWS | Deployment, scaling |

Even with Redis holding seats, PostgreSQL has the final say on who owns a seat.
