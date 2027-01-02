package com.bookmyshow.backend.entity;

import jakarta.persistence.Embeddable;

/*
Booking_seats has a primary key made of two columns,
and this record represents it
*/
@Embeddable
public record BookingSeatId(Long bookingId, Long showSeatId) {
}
