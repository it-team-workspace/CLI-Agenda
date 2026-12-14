package com.cliagenda.event.model;

import com.cliagenda.common.exception.ValidationException;

import java.time.LocalDateTime;

public class Event {
    private final Integer id;
    private final String title;
    private final String description;
    private final EventType eventType;
    private final LocalDateTime startsAt;
    private final LocalDateTime endsAt;
    private final String location;
    private final Recurrence recurrence;
    private final LocalDateTime recurrenceUntil;
    private final LocalDateTime createdAt;
    private final LocalDateTime updatedAt;

    private Event(Integer id, String title, String description, EventType eventType, LocalDateTime startsAt,
                 LocalDateTime endsAt, String location, Recurrence recurrence, LocalDateTime recurrenceUntil,
                 LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.title = validateTitle(title);
        this.description = validateDescription(description);
        this.eventType = validateEventType(eventType);
        this.startsAt = validateStartDate(startsAt);
        this.endsAt = validateEndDate(startsAt, endsAt);
        this.location = location;
        this.recurrence = validateRecurrenceType(recurrence);
        this.recurrenceUntil = validateRecurrenceUntilDate(recurrence, endsAt, recurrenceUntil);
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public static Event createEvent(String title, String description, EventType eventType,
                                    LocalDateTime startsAt, LocalDateTime endsAt, String location,
                                    Recurrence recurrence, LocalDateTime recurrenceUntil) {
        return new Event(null, title, description, eventType,
                startsAt, endsAt, location,
                recurrence, recurrenceUntil,
                null, null);
    }

    public int getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public EventType getEventType() {
        return eventType;
    }

    public LocalDateTime getStartsAt() {
        return startsAt;
    }

    public LocalDateTime getEndsAt() {
        return endsAt;
    }

    public String getLocation() {
        return location;
    }

    public Recurrence getRecurrence() {
        return recurrence;
    }

    public LocalDateTime getRecurrenceUntil() {
        return recurrenceUntil;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    private static String validateTitle(String title) {
        if (title == null || title.isBlank()) {
            throw new ValidationException("Title cannot be empty");
        }

        return title;
    }

    private static String validateDescription(String description) {
        if (description == null || description.isBlank()) {
            throw new ValidationException("Description cannot be empty");
        }

        return description;
    }

    private static LocalDateTime validateStartDate(LocalDateTime startDate) {
        if (startDate != null && startDate.isBefore(LocalDateTime.now())) {
            throw new ValidationException("Start date cannot be earlier than today");
        }

        return startDate;
    }

    private static LocalDateTime validateEndDate(LocalDateTime startDate, LocalDateTime endDate) {
        if (endDate.isBefore(startDate)) {
            throw new ValidationException("End date cannot be earlier than start date");
        }

        return endDate;
    }

    private static LocalDateTime validateRecurrenceUntilDate(Recurrence recurrence, LocalDateTime endDate, LocalDateTime recurrenceUntil) {
        if (recurrence.getLabel().equals("None")) {
            return null;
        }

        if (recurrenceUntil.isBefore(endDate)) {
            throw new ValidationException("Recurrence date cannot be earlier than end date");
        }

        return recurrenceUntil;
    }

    private static EventType validateEventType(EventType eventType) {
        if (eventType == null) {
            return EventType.OTHER;
        }

        return eventType;
    }

    private static Recurrence validateRecurrenceType(Recurrence recurrence) {
        if (recurrence == null) {
            return Recurrence.NONE;
        }

        return recurrence;
    }
}
