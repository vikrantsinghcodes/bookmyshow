package com.bookmyshow.backend.dto;

import com.bookmyshow.backend.entity.SeatStatus;
import com.bookmyshow.backend.entity.ShowSeat;

import java.math.BigDecimal;

public record ShowSeatResponse(Long id, String seatNo, BigDecimal price, SeatStatus status) {
    public static ShowSeatResponse from(ShowSeat seat) {
        return new ShowSeatResponse(seat.getId(), seat.getSeatNo(),
                seat.getPrice(), seat.getStatus());
    }
}
