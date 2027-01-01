package com.bookmyshow.backend.controller;

import com.bookmyshow.backend.dto.EventResponse;
import com.bookmyshow.backend.dto.ShowSeatResponse;
import com.bookmyshow.backend.service.EventService;
import com.bookmyshow.backend.service.ShowSeatService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/events")
public class EventController {
    private final EventService eventService;
    private final ShowSeatService showSeatService;

    public EventController(EventService eventService, ShowSeatService showSeatService) {
        this.eventService = eventService;
        this.showSeatService = showSeatService;
    }

    @GetMapping
    public List<EventResponse> findAll(){
        return eventService.findAll();
    }

    @GetMapping("/{id}/seats")
    public List<ShowSeatResponse> findSeats(@PathVariable Long id) {
        return showSeatService.findByEventId(id);
    }
}
