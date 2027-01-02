package com.bookmyshow.backend.dto;

import com.bookmyshow.backend.entity.Booking;
import com.bookmyshow.backend.entity.BookingStatus;
import com.bookmyshow.backend.entity.ShowSeat;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record BookingResponse(Long id, Long eventId, BookingStatus status,
                              List<String> seats, BigDecimal totalAmount, Instant holdExpiresAt) {

    public static BookingResponse from(Booking booking, List<ShowSeat> seats){
        return new BookingResponse(booking.getId(),
                booking.getEventId(),
                booking.getStatus(),
                seats.stream().map(ShowSeat::getSeatNo).toList(),
                booking.getTotalAmount(),
                booking.getHoldExpiresAt());
    }
}
