package com.bookmyshow.backend.controller;

import com.bookmyshow.backend.dto.BookingResponse;
import com.bookmyshow.backend.dto.CreateBookingRequest;
import com.bookmyshow.backend.service.BookingService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/bookings")
public class BookingController {

    private static final Long TEST_USER_ID = 1L;
    private final BookingService bookingService;

    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BookingResponse create(@Valid @RequestBody CreateBookingRequest request){
        return bookingService.create(TEST_USER_ID, request);
    }

}
