package com.bookmyshow.backend.service;

import com.bookmyshow.backend.dto.EventResponse;
import com.bookmyshow.backend.repository.EventRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class EventService {

    private final EventRepository eventRepository;
    public EventService(EventRepository eventRepository){
        this.eventRepository = eventRepository;
    }

    @Transactional(readOnly = true)
    public List<EventResponse> findAll(){
        return eventRepository.findAllByOrderByStartsAtAsc().stream()
                .map(EventResponse::from)
                .toList();
    }

}
