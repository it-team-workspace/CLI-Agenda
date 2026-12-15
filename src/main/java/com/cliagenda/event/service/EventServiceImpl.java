package com.cliagenda.event.service;

import com.cliagenda.common.exception.ValidationException;
import com.cliagenda.event.dto.CreateEventDto;
import com.cliagenda.event.dto.EventDto;
import com.cliagenda.event.dto.EventOccurrenceDto;
import com.cliagenda.event.dto.UpdateEventDto;
import com.cliagenda.event.mapper.EventMapper;
import com.cliagenda.event.model.Event;
import com.cliagenda.event.model.Recurrence;
import com.cliagenda.event.repository.EventRepository;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.NoSuchElementException;

public class EventServiceImpl implements EventService {
    private final EventRepository eventRepository;

    public EventServiceImpl(EventRepository eventRepository) {
        this.eventRepository = eventRepository;
    }

    @Override
    public EventDto create(CreateEventDto dto) {
        Event saved = eventRepository.save(EventMapper.toEntity(dto));

        return EventMapper.toDto(saved);
    }

    @Override
    public EventDto findById(int id) {
        return EventMapper.toDto(getEventOrThrow(id));
    }

    @Override
    public List<EventDto> findAll() {
        return EventMapper.toDtoList(eventRepository.findAll());
    }

    @Override
    public List<EventDto> findByTitle(String text) {
        return EventMapper.toDtoList(eventRepository.findByTitle(validateSearchText(text)));
    }

    @Override
    public List<EventDto> findByLocation(String text) {
        return EventMapper.toDtoList(eventRepository.findByLocation(validateSearchText(text)));
    }

    @Override
    public List<EventOccurrenceDto> findBetween(LocalDate from, LocalDate to) {
        if (from == null || to == null) {
            throw new ValidationException("Both dates are required");
        }
        if (from.isAfter(to)) {
            throw new ValidationException("Start date cannot be after end date");
        }

        return findOccurrences(from.atStartOfDay(), to.plusDays(1).atStartOfDay());
    }

    @Override
    public List<EventOccurrenceDto> findUpcoming(int days) {
        if (days <= 0) {
            throw new ValidationException("Number of days must be greater than zero");
        }

        LocalDateTime now = LocalDateTime.now();

        return findOccurrences(now, now.plusDays(days));
    }

    @Override
    public EventDto update(UpdateEventDto dto) {
        if (dto.id() == null) {
            throw new ValidationException("Event id is required to update");
        }

        Event event = getEventOrThrow(dto.id());
        EventMapper.updateEntity(event, dto);

        if (!eventRepository.update(event)) {
            throw notFound(event.getId());
        }

        return EventMapper.toDto(getEventOrThrow(event.getId()));
    }

    @Override
    public void delete(int id) {
        if (!eventRepository.deleteById(id)) {
            throw notFound(id);
        }
    }

    private List<EventOccurrenceDto> findOccurrences(LocalDateTime from, LocalDateTime toExclusive) {
        List<EventOccurrenceDto> occurrences = new ArrayList<>();

        for (Event event : eventRepository.findCandidatesBetween(from, toExclusive)) {
            occurrences.addAll(expandOccurrences(event, from, toExclusive));
        }

        occurrences.sort(Comparator.comparing(EventOccurrenceDto::startsAt)
                .thenComparing(occurrence -> occurrence.event().id()));

        return occurrences;
    }

    private List<EventOccurrenceDto> expandOccurrences(Event event, LocalDateTime from, LocalDateTime toExclusive) {
        EventDto dto = EventMapper.toDto(event);
        Duration duration = durationOf(event);
        List<EventOccurrenceDto> occurrences = new ArrayList<>();

        for (LocalDateTime start : occurrenceStarts(event, duration, from, toExclusive)) {
            LocalDateTime end = start.plus(duration);

            if (overlaps(start, end, from, toExclusive)) {
                occurrences.add(new EventOccurrenceDto(dto, start, duration.isZero() ? null : end));
            }
        }

        return occurrences;
    }

    private static List<LocalDateTime> occurrenceStarts(Event event, Duration duration,
                                                        LocalDateTime from, LocalDateTime toExclusive) {
        LocalDateTime firstStart = event.getStartsAt();
        Recurrence recurrence = event.getRecurrence();

        if (recurrence == Recurrence.NONE) {
            return List.of(firstStart);
        }

        long repetitions = recurrence.repetitionsBetween(firstStart, from.minus(duration));
        LocalDateTime start = recurrence.advance(firstStart, repetitions);

        List<LocalDateTime> starts = new ArrayList<>();

        while (start.isBefore(toExclusive) && !isAfterLastDay(start, event.getRecurrenceUntil())) {
            starts.add(start);
            repetitions++;
            start = recurrence.advance(firstStart, repetitions);
        }

        return starts;
    }

    private static Duration durationOf(Event event) {
        if (event.getEndsAt() == null) {
            return Duration.ZERO;
        }

        return Duration.between(event.getStartsAt(), event.getEndsAt());
    }

    private static boolean overlaps(LocalDateTime start, LocalDateTime end,
                                    LocalDateTime from, LocalDateTime toExclusive) {
        return start.isBefore(toExclusive) && !end.isBefore(from);
    }

    private static boolean isAfterLastDay(LocalDateTime start, LocalDateTime recurrenceUntil) {
        return recurrenceUntil != null && start.toLocalDate().isAfter(recurrenceUntil.toLocalDate());
    }

    private static String validateSearchText(String text) {
        if (text == null || text.isBlank()) {
            throw new ValidationException("Search text cannot be empty");
        }

        return text.strip();
    }

    private Event getEventOrThrow(int id) {
        return eventRepository.findById(id).orElseThrow(() -> notFound(id));
    }

    private static NoSuchElementException notFound(int id) {
        return new NoSuchElementException("Event " + id + " does not exist");
    }
}
