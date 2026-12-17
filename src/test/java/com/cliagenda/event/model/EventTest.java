package com.cliagenda.event.model;

import com.cliagenda.common.exception.ValidationException;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class EventTest {

    private static final LocalDateTime NOW = LocalDateTime.now();
    private static final LocalDateTime TOMORROW = NOW.plusDays(1);
    private static final LocalDateTime YESTERDAY = NOW.minusDays(1);
    private static final LocalDateTime CREATED_AT = NOW.minusDays(10);

    private Event pastEventFromDatabase() {
        return Event.createFromDatabase(1, "Old meeting", null, EventType.APPOINTMENT,
                NOW.minusDays(5), null, null, Recurrence.NONE, null, CREATED_AT, CREATED_AT);
    }

    @Test
    void createEvent_withValidData_isCreated() {
        LocalDateTime endsAt = TOMORROW.plusHours(1);

        Event event = Event.createEvent("Dentist", "Check-up", EventType.APPOINTMENT,
                TOMORROW, endsAt, "Clinic", Recurrence.NONE, null);

        assertNull(event.getId());
        assertEquals("Dentist", event.getTitle());
        assertEquals(TOMORROW, event.getStartsAt());
        assertEquals(endsAt, event.getEndsAt());
        assertEquals("Clinic", event.getLocation());
    }

    @Test
    void createEvent_withoutTypeAndRecurrence_usesDefaults() {
        Event event = Event.createEvent("Dentist", null, null, TOMORROW, null, null, null, null);

        assertEquals(EventType.OTHER, event.getEventType());
        assertEquals(Recurrence.NONE, event.getRecurrence());
    }

    @Test
    void createEvent_withBlankTitle_throwsException() {
        assertThrows(ValidationException.class,
                () -> Event.createEvent("   ", null, null, TOMORROW, null, null, null, null));
    }

    @Test
    void createEvent_withSpacesInTitle_stripsTitle() {
        Event event = Event.createEvent("  Dentist  ", null, null, TOMORROW, null, null, null, null);

        assertEquals("Dentist", event.getTitle());
    }

    @Test
    void createEvent_withoutStartDate_throwsException() {
        assertThrows(ValidationException.class,
                () -> Event.createEvent("Dentist", null, null, null, null, null, null, null));
    }

    @Test
    void createEvent_withPastStartDate_throwsException() {
        assertThrows(ValidationException.class,
                () -> Event.createEvent("Dentist", null, null, YESTERDAY, null, null, null, null));
    }

    @Test
    void createEvent_withoutEndDate_isAllowed() {
        Event event = Event.createEvent("Dentist", null, null, TOMORROW, null, null, null, null);

        assertNull(event.getEndsAt());
    }

    @Test
    void createEvent_withEndDateBeforeStartDate_throwsException() {
        assertThrows(ValidationException.class,
                () -> Event.createEvent("Dentist", null, null, TOMORROW, TOMORROW.minusHours(1),
                        null, null, null));
    }

    @Test
    void createEvent_withEndDateEqualToStartDate_throwsException() {
        assertThrows(ValidationException.class,
                () -> Event.createEvent("Dentist", null, null, TOMORROW, TOMORROW, null, null, null));
    }

    @Test
    void createEvent_withoutRecurrence_ignoresRecurrenceUntil() {
        Event event = Event.createEvent("Dentist", null, null, TOMORROW, null, null,
                Recurrence.NONE, TOMORROW.plusDays(30));

        assertNull(event.getRecurrenceUntil());
    }

    @Test
    void createEvent_repeatingWithoutRecurrenceUntil_isAllowed() {
        Event event = Event.createEvent("Gym", null, null, TOMORROW, null, null, Recurrence.WEEKLY, null);

        assertEquals(Recurrence.WEEKLY, event.getRecurrence());
        assertNull(event.getRecurrenceUntil());
    }

    @Test
    void createEvent_withRecurrenceUntilBeforeStartDate_throwsException() {
        assertThrows(ValidationException.class,
                () -> Event.createEvent("Gym", null, null, TOMORROW, null, null,
                        Recurrence.WEEKLY, TOMORROW.minusDays(2)));
    }

    @Test
    void createFromDatabase_withPastStartDate_isAllowed() {
        assertDoesNotThrow(this::pastEventFromDatabase);
    }

    @Test
    void reschedule_withSamePastStartDate_isAllowed() {
        Event event = pastEventFromDatabase();
        LocalDateTime sameStart = event.getStartsAt();

        assertDoesNotThrow(() -> event.reschedule(sameStart, null, Recurrence.NONE, null));
        assertEquals(sameStart, event.getStartsAt());
    }

    @Test
    void reschedule_withNewPastStartDate_throwsException() {
        Event event = pastEventFromDatabase();

        assertThrows(ValidationException.class,
                () -> event.reschedule(YESTERDAY, null, Recurrence.NONE, null));
    }
}
