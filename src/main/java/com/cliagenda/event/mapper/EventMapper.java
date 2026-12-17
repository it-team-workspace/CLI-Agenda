package com.cliagenda.event.mapper;

import com.cliagenda.event.dto.CreateEventDto;
import com.cliagenda.event.dto.EventDto;
import com.cliagenda.event.dto.UpdateEventDto;
import com.cliagenda.event.model.Event;

import java.util.List;

public final class EventMapper {
    private EventMapper() { }

    public static Event toEntity(CreateEventDto dto) {
        return Event.createEvent(dto.title(), dto.description(), dto.eventType(), dto.startsAt(), dto.endsAt(),
                dto.location(), dto.recurrence(), dto.recurrenceUntil());
    }

    public static void updateEntity(Event event, UpdateEventDto dto) {
        event.setTitle(dto.title());
        event.setDescription(dto.description());
        event.setEventType(dto.eventType());
        event.setLocation(dto.location());
        event.reschedule(dto.startsAt(), dto.endsAt(), dto.recurrence(), dto.recurrenceUntil());
    }

    public static EventDto toDto(Event event) {
        return new EventDto(event.getId(), event.getTitle(), event.getDescription(), event.getEventType(),
                event.getStartsAt(), event.getEndsAt(), event.getLocation(), event.getRecurrence(),
                event.getRecurrenceUntil(), event.getCreatedAt(), event.getUpdatedAt());
    }

    public static List<EventDto> toDtoList(List<Event> events) {
        return events.stream().map(EventMapper::toDto).toList();
    }
}
