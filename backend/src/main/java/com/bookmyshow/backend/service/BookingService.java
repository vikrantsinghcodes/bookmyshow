package com.bookmyshow.backend.service;

import com.bookmyshow.backend.dto.BookingResponse;
import com.bookmyshow.backend.dto.CreateBookingRequest;
import com.bookmyshow.backend.entity.Booking;
import com.bookmyshow.backend.entity.BookingSeat;
import com.bookmyshow.backend.entity.SeatStatus;
import com.bookmyshow.backend.entity.ShowSeat;
import com.bookmyshow.backend.repository.BookingRepository;
import com.bookmyshow.backend.repository.BookingSeatRepository;
import com.bookmyshow.backend.repository.ShowSeatRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.List;

@Service
public class BookingService {
    private static final Duration HOLD_TIME = Duration.ofMinutes(5);

    private final ShowSeatRepository showSeatRepository;
    private final BookingRepository bookingRepository;
    private final BookingSeatRepository bookingSeatRepository;

    public BookingService(ShowSeatRepository showSeatRepository,
                          BookingRepository bookingRepository,
                          BookingSeatRepository bookingSeatRepository) {
        this.showSeatRepository = showSeatRepository;
        this.bookingRepository = bookingRepository;
        this.bookingSeatRepository = bookingSeatRepository;

    }

    @Transactional
    public BookingResponse create(Long userId, CreateBookingRequest request) {
        // 1. Load the seats, only if they belong to this event
        List<ShowSeat> seats = showSeatRepository
                .findByEventIdAndIdInOrderById(request.eventId(), request.seatIds());
        if (seats.size() != request.seatIds().size()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Seat not found for this event");
        }

        // 2. Check that every seat is free
        boolean allAvailable = seats.stream()
                .allMatch(seat -> seat.getStatus() == SeatStatus.AVAILABLE);
        if (!allAvailable) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Seat already taken");
        }

        // 3. Create the booking
        BigDecimal total = seats.stream()
                .map(ShowSeat::getPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        Booking booking = bookingRepository.save(
                new Booking(userId, request.eventId(), total, Instant.now().plus(HOLD_TIME)));

        // 4. Record the seats and hold them
        for (ShowSeat seat : seats) {
            bookingSeatRepository.save(new BookingSeat(booking.getId(), seat));
            seat.hold(booking.getId());
        }

        return BookingResponse.from(booking, seats);
    }


}
