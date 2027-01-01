package com.bookmyshow.backend.service;

import com.bookmyshow.backend.dto.ShowSeatResponse;
import com.bookmyshow.backend.repository.EventRepository;
import com.bookmyshow.backend.repository.ShowSeatRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class ShowSeatService {

    private final EventRepository eventRepository;
    private final ShowSeatRepository showSeatRepository;

    public ShowSeatService(EventRepository eventRepository, ShowSeatRepository showSeatRepository) {
        this.eventRepository = eventRepository;
        this.showSeatRepository = showSeatRepository;
    }

    @Transactional(readOnly = true)
    public List<ShowSeatResponse> findByEventId(Long eventId) {
        if (!eventRepository.existsById(eventId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Event not found");
        }
        return showSeatRepository.findByEventIdOrderById(eventId).stream()
                .map(ShowSeatResponse::from)
                .toList();
    }
}
