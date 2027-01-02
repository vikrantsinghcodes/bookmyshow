package com.bookmyshow.backend.repository;

import com.bookmyshow.backend.entity.BookingSeat;
import com.bookmyshow.backend.entity.BookingSeatId;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BookingSeatRepository extends JpaRepository<BookingSeat, BookingSeatId> {
}
