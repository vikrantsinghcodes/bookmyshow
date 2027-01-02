package com.bookmyshow.backend.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.Set;

public record CreateBookingRequest(@NotNull Long eventId,
                                   @NotEmpty @Size(max = 10) Set<@NotNull Long> seatIds) {
}
