package com.cliagenda.event.model;

import com.cliagenda.common.exception.ValidationException;

import java.time.LocalDateTime;
import java.util.Objects;

public class Event {
    private static final int MAX_TITLE_LENGTH = 100;
    private static final int MAX_DESCRIPTION_LENGTH = 1000;
    private static final int MAX_LOCATION_LENGTH = 300;

    private final Integer id;
    private String title;
    private String description;
    private EventType eventType;
    private LocalDateTime startsAt;
    private LocalDateTime endsAt;
    private String location;
    private Recurrence recurrence;
    private LocalDateTime recurrenceUntil;
    private final LocalDateTime createdAt;
    private final LocalDateTime updatedAt;

    private Event(Integer id, String title, String description, EventType eventType, LocalDateTime startsAt,
                  LocalDateTime endsAt, String location, Recurrence recurrence, LocalDateTime recurrenceUntil,
                  LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.title = validateTitle(title);
        this.description = validateDescription(description);
        this.eventType = validateEventType(eventType);
        this.startsAt = validateStartsAt(startsAt);
        this.endsAt = validateEndsAt(startsAt, endsAt);
        this.location = validateLocation(location);
        this.recurrence = validateRecurrence(recurrence);
        this.recurrenceUntil = validateRecurrenceUntil(this.recurrence, startsAt, recurrenceUntil);
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public static Event createEvent(String title, String description, EventType eventType,
                                    LocalDateTime startsAt, LocalDateTime endsAt, String location,
                                    Recurrence recurrence, LocalDateTime recurrenceUntil) {
        return new Event(null, title, description, eventType,
                validateNotInPast(startsAt), endsAt, location,
                recurrence, recurrenceUntil,
                null, null);
    }

    public static Event createFromDatabase(Integer id, String title, String description, EventType eventType,
                                           LocalDateTime startsAt, LocalDateTime endsAt, String location,
                                           Recurrence recurrence, LocalDateTime recurrenceUntil,
                                           LocalDateTime createdAt, LocalDateTime updatedAt) {
        return new Event(id, title, description, eventType,
                startsAt, endsAt, location,
                recurrence, recurrenceUntil,
                createdAt, updatedAt);
    }

    public Integer getId() {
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

    public void setTitle(String title) {
        this.title = validateTitle(title);
    }

    public void setDescription(String description) {
        this.description = validateDescription(description);
    }

    public void setEventType(EventType eventType) {
        this.eventType = validateEventType(eventType);
    }

    public void setLocation(String location) {
        this.location = validateLocation(location);
    }

    public void reschedule(LocalDateTime startsAt, LocalDateTime endsAt,
                           Recurrence recurrence, LocalDateTime recurrenceUntil) {
        LocalDateTime validStartsAt = validateStartsAt(startsAt);
        if (!Objects.equals(this.startsAt, validStartsAt)) {
            validateNotInPast(validStartsAt);
        }

        LocalDateTime validEndsAt = validateEndsAt(validStartsAt, endsAt);
        Recurrence validRecurrence = validateRecurrence(recurrence);
        LocalDateTime validRecurrenceUntil = validateRecurrenceUntil(validRecurrence, validStartsAt, recurrenceUntil);

        this.startsAt = validStartsAt;
        this.endsAt = validEndsAt;
        this.recurrence = validRecurrence;
        this.recurrenceUntil = validRecurrenceUntil;
    }

    private static String validateTitle(String title) {
        if (title == null || title.isBlank()) {
            throw new ValidationException("Title cannot be empty");
        }

        String stripped = title.strip();
        if (stripped.length() > MAX_TITLE_LENGTH) {
            throw new ValidationException("Title cannot exceed " + MAX_TITLE_LENGTH + " characters");
        }

        return stripped;
    }

    private static String validateDescription(String description) {
        if (description != null && description.length() > MAX_DESCRIPTION_LENGTH) {
            throw new ValidationException("Description cannot exceed " + MAX_DESCRIPTION_LENGTH + " characters");
        }

        return description;
    }

    private static String validateLocation(String location) {
        if (location != null && location.length() > MAX_LOCATION_LENGTH) {
            throw new ValidationException("Location cannot exceed " + MAX_LOCATION_LENGTH + " characters");
        }

        return location;
    }

    private static LocalDateTime validateStartsAt(LocalDateTime startsAt) {
        if (startsAt == null) {
            throw new ValidationException("Start date cannot be empty");
        }

        return startsAt;
    }

    private static LocalDateTime validateNotInPast(LocalDateTime startsAt) {
        if (startsAt != null && startsAt.isBefore(LocalDateTime.now())) {
            throw new ValidationException("Start date cannot be earlier than now");
        }

        return startsAt;
    }

    private static LocalDateTime validateEndsAt(LocalDateTime startsAt, LocalDateTime endsAt) {
        if (endsAt != null && !endsAt.isAfter(startsAt)) {
            throw new ValidationException("End date must be later than start date");
        }

        return endsAt;
    }

    private static LocalDateTime validateRecurrenceUntil(Recurrence recurrence, LocalDateTime startsAt,
                                                         LocalDateTime recurrenceUntil) {
        if (recurrence == Recurrence.NONE) {
            return null;
        }

        if (recurrenceUntil != null && recurrenceUntil.toLocalDate().isBefore(startsAt.toLocalDate())) {
            throw new ValidationException("Recurrence end date cannot be earlier than the start date");
        }

        return recurrenceUntil;
    }

    private static EventType validateEventType(EventType eventType) {
        if (eventType == null) {
            return EventType.OTHER;
        }

        return eventType;
    }

    private static Recurrence validateRecurrence(Recurrence recurrence) {
        if (recurrence == null) {
            return Recurrence.NONE;
        }

        return recurrence;
    }
}
