package com.bookmyshow.backend.repository;

import com.bookmyshow.backend.entity.ShowSeat;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ShowSeatRepository extends JpaRepository<ShowSeat, Long> {
    List<ShowSeat> findByEventIdOrderById(Long eventId);
}
