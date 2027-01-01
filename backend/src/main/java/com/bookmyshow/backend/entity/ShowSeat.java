package com.bookmyshow.backend.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;

@Entity
@Table(name = "show_seats")
public class ShowSeat {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long eventId;
    private String seatNo;
    private BigDecimal price;

    @Enumerated(EnumType.STRING)
    private SeatStatus status;

    protected ShowSeat() {} // required by JPA

    public Long getEventId() {
        return eventId;
    }

    public Long getId() {
        return id;
    }

    public String getSeatNo() {
        return seatNo;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public SeatStatus getStatus() {
        return status;
    }
}
