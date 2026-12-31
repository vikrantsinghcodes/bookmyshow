package com.bookmyshow.backend.entity;

import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "events")
public class Event
{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    private String venue;
    private Instant startsAt;

    public Long getId() {
        return id;
    }
    public String getVenue() {
        return venue;
    }
    public String getName() {
        return name;
    }

    public Instant getStartsAt() {
        return startsAt;
    }
}
