package com.cliagenda.event.repository;

import com.cliagenda.event.model.Event;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface EventRepository {
    Event save(Event event);

    Optional<Event> findById(int id);

    List<Event> findAll();

    List<Event> findByTitle(String text);

    List<Event> findByLocation(String text);

    List<Event> findCandidatesBetween(LocalDateTime from, LocalDateTime toExclusive);

    boolean update(Event event);

    boolean deleteById(int id);
}
