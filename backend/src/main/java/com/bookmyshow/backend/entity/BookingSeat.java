package com.bookmyshow.backend.entity;

import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;

@Entity
@Table(name = "booking_seats")
public class BookingSeat {

    @EmbeddedId
    private BookingSeatId id;
    private BigDecimal price;

    protected BookingSeat(){};

    public BookingSeat(Long bookingId, ShowSeat seat) {
        this.id = new BookingSeatId(bookingId, seat.getId());
        this.price = seat.getPrice();
    }

    public BookingSeatId getId() {
        return id;
    }

    public BigDecimal getPrice() {
        return price;
    }
}
