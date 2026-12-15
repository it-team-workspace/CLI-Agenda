package com.cliagenda.event.service;

import com.cliagenda.event.dto.CreateEventDto;
import com.cliagenda.event.dto.EventDto;
import com.cliagenda.event.dto.EventOccurrenceDto;
import com.cliagenda.event.dto.UpdateEventDto;

import java.time.LocalDate;
import java.util.List;

public interface EventService {
    EventDto create(CreateEventDto dto);

    EventDto findById(int id);

    List<EventDto> findAll();

    List<EventDto> findByTitle(String text);

    List<EventDto> findByLocation(String text);

    List<EventOccurrenceDto> findBetween(LocalDate from, LocalDate to);

    List<EventOccurrenceDto> findUpcoming(int days);

    EventDto update(UpdateEventDto dto);

    void delete(int id);
}
