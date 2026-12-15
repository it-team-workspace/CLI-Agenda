package com.cliagenda.event.service;

import com.cliagenda.common.exception.ValidationException;
import com.cliagenda.event.dto.CreateEventDto;
import com.cliagenda.event.dto.EventDto;
import com.cliagenda.event.dto.EventOccurrenceDto;
import com.cliagenda.event.dto.UpdateEventDto;
import com.cliagenda.event.model.Event;
import com.cliagenda.event.model.EventType;
import com.cliagenda.event.model.Recurrence;
import com.cliagenda.event.repository.EventRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class EventServiceImplTest {

    private static final int EXISTING_ID = 1;
    private static final int NON_EXISTENT_ID = 99;
    private static final LocalDateTime STARTS_AT = LocalDateTime.now().plusDays(3).withNano(0);
    private static final LocalDateTime CREATED_AT = LocalDateTime.of(2026, 12, 1, 10, 0);

    private EventRepository eventRepository;
    private EventService eventService;

    @BeforeEach
    void setUp() {
        eventRepository = mock(EventRepository.class);
        eventService = new EventServiceImpl(eventRepository);
    }

    // helpers

    private static Event event(int id, String title, LocalDateTime startsAt, LocalDateTime endsAt,
                               Recurrence recurrence, LocalDateTime recurrenceUntil) {
        return Event.createFromDatabase(id, title, null, EventType.OTHER, startsAt, endsAt, "Barcelona",
                recurrence, recurrenceUntil, CREATED_AT, CREATED_AT);
    }

    private static Event simpleEvent(int id, String title) {
        return event(id, title, STARTS_AT, null, Recurrence.NONE, null);
    }

    private static List<LocalDateTime> starts(List<EventOccurrenceDto> occurrences) {
        return occurrences.stream().map(EventOccurrenceDto::startsAt).toList();
    }

    private static LocalDateTime at(int year, int month, int day) {
        return LocalDateTime.of(year, month, day, 10, 0);
    }

    // create

    @Test
    void create_validDto_returnsSavedEvent() {
        CreateEventDto dto = new CreateEventDto("Dentist", null, EventType.APPOINTMENT, STARTS_AT, null,
                "Barcelona", Recurrence.NONE, null);
        when(eventRepository.save(any(Event.class))).thenReturn(simpleEvent(EXISTING_ID, "Dentist"));

        EventDto result = eventService.create(dto);

        assertEquals(EXISTING_ID, result.id());
        assertEquals("Dentist", result.title());
    }

    @Test
    void create_startInThePast_throwsAndDoesNotSave() {
        CreateEventDto dto = new CreateEventDto("Old", null, null, LocalDateTime.now().minusDays(1), null,
                null, null, null);

        assertThrows(ValidationException.class, () -> eventService.create(dto));
        verifyNoInteractions(eventRepository);
    }

    // findById

    @Test
    void findById_existing_returnsEvent() {
        when(eventRepository.findById(EXISTING_ID)).thenReturn(Optional.of(simpleEvent(EXISTING_ID, "Dentist")));

        assertEquals("Dentist", eventService.findById(EXISTING_ID).title());
    }

    @Test
    void findById_nonExistent_throws() {
        when(eventRepository.findById(NON_EXISTENT_ID)).thenReturn(Optional.empty());

        assertThrows(NoSuchElementException.class, () -> eventService.findById(NON_EXISTENT_ID));
    }

    // findAll / search

    @Test
    void findAll_returnsAllEvents() {
        when(eventRepository.findAll()).thenReturn(List.of(simpleEvent(1, "A"), simpleEvent(2, "B")));

        assertEquals(2, eventService.findAll().size());
    }

    @Test
    void findByTitle_stripsText() {
        when(eventRepository.findByTitle("party")).thenReturn(List.of(simpleEvent(1, "Party")));

        assertEquals(1, eventService.findByTitle("  party ").size());
        verify(eventRepository).findByTitle("party");
    }

    @Test
    void findByTitle_blankText_throws() {
        assertThrows(ValidationException.class, () -> eventService.findByTitle("  "));
        verifyNoInteractions(eventRepository);
    }

    @Test
    void findByLocation_stripsText() {
        when(eventRepository.findByLocation("Barcelona")).thenReturn(List.of(simpleEvent(1, "Party")));

        assertEquals(1, eventService.findByLocation(" Barcelona ").size());
        verify(eventRepository).findByLocation("Barcelona");
    }

    @Test
    void findByLocation_nullText_throws() {
        assertThrows(ValidationException.class, () -> eventService.findByLocation(null));
        verifyNoInteractions(eventRepository);
    }

    // update

    @Test
    void update_existing_returnsUpdatedEvent() {
        when(eventRepository.findById(EXISTING_ID))
                .thenReturn(Optional.of(simpleEvent(EXISTING_ID, "Old title")))
                .thenReturn(Optional.of(simpleEvent(EXISTING_ID, "New title")));
        when(eventRepository.update(any(Event.class))).thenReturn(true);
        UpdateEventDto dto = new UpdateEventDto(EXISTING_ID, "New title", null, EventType.OTHER, STARTS_AT,
                null, "Barcelona", Recurrence.WEEKLY, null);

        assertEquals("New title", eventService.update(dto).title());
        verify(eventRepository).update(any(Event.class));
    }

    @Test
    void update_withoutId_throws() {
        UpdateEventDto dto = new UpdateEventDto(null, "Title", null, null, STARTS_AT, null, null, null, null);

        assertThrows(ValidationException.class, () -> eventService.update(dto));
        verifyNoInteractions(eventRepository);
    }

    @Test
    void update_nonExistent_throwsAndDoesNotUpdate() {
        when(eventRepository.findById(NON_EXISTENT_ID)).thenReturn(Optional.empty());
        UpdateEventDto dto = new UpdateEventDto(NON_EXISTENT_ID, "Title", null, null, STARTS_AT,
                null, null, null, null);

        assertThrows(NoSuchElementException.class, () -> eventService.update(dto));
        verify(eventRepository, never()).update(any(Event.class));
    }

    // delete

    @Test
    void delete_existing_deletes() {
        when(eventRepository.deleteById(EXISTING_ID)).thenReturn(true);

        eventService.delete(EXISTING_ID);

        verify(eventRepository).deleteById(EXISTING_ID);
    }

    @Test
    void delete_nonExistent_throws() {
        when(eventRepository.deleteById(NON_EXISTENT_ID)).thenReturn(false);

        assertThrows(NoSuchElementException.class, () -> eventService.delete(NON_EXISTENT_ID));
    }

    // findBetween: validation

    @Test
    void findBetween_nullDate_throws() {
        assertThrows(ValidationException.class, () -> eventService.findBetween(null, LocalDate.now()));
        verifyNoInteractions(eventRepository);
    }

    @Test
    void findBetween_fromAfterTo_throws() {
        LocalDate today = LocalDate.now();

        assertThrows(ValidationException.class, () -> eventService.findBetween(today, today.minusDays(1)));
        verifyNoInteractions(eventRepository);
    }

    @Test
    void findBetween_queriesWholeDaysInclusive() {
        LocalDate from = LocalDate.of(2027, 1, 1);
        LocalDate to = LocalDate.of(2027, 1, 31);
        when(eventRepository.findCandidatesBetween(any(), any())).thenReturn(List.of());

        eventService.findBetween(from, to);

        verify(eventRepository).findCandidatesBetween(from.atStartOfDay(), LocalDate.of(2027, 2, 1).atStartOfDay());
    }

    // findBetween: recurrence expansion

    @Test
    void findBetween_nonRepeatingEvent_returnsSingleOccurrence() {
        Event single = event(1, "Dentist", at(2027, 1, 10), at(2027, 1, 10).plusHours(1), Recurrence.NONE, null);
        when(eventRepository.findCandidatesBetween(any(), any())).thenReturn(List.of(single));

        List<EventOccurrenceDto> result = eventService.findBetween(LocalDate.of(2027, 1, 1), LocalDate.of(2027, 1, 31));

        assertEquals(List.of(at(2027, 1, 10)), starts(result));
        assertEquals(at(2027, 1, 10).plusHours(1), result.getFirst().endsAt());
    }

    @Test
    void findBetween_weeklyEvent_expandsOccurrencesInsideRange() {
        Event weekly = event(1, "Football", at(2026, 12, 1), null, Recurrence.WEEKLY, null);
        when(eventRepository.findCandidatesBetween(any(), any())).thenReturn(List.of(weekly));

        List<EventOccurrenceDto> result = eventService.findBetween(LocalDate.of(2026, 12, 10), LocalDate.of(2026, 12, 31));

        assertEquals(List.of(at(2026, 12, 15), at(2026, 12, 22), at(2026, 12, 29)), starts(result));
        assertNull(result.getFirst().endsAt());
        assertEquals(at(2026, 12, 1), result.getFirst().event().startsAt());
    }

    @Test
    void findBetween_monthlyOnDay31_clampsShortMonthsWithoutDrift() {
        Event monthly = event(1, "Pay rent", at(2027, 1, 31), null, Recurrence.MONTHLY, null);
        when(eventRepository.findCandidatesBetween(any(), any())).thenReturn(List.of(monthly));

        List<EventOccurrenceDto> result = eventService.findBetween(LocalDate.of(2027, 1, 1), LocalDate.of(2027, 4, 30));

        assertEquals(List.of(at(2027, 1, 31), at(2027, 2, 28), at(2027, 3, 31), at(2027, 4, 30)), starts(result));
    }

    @Test
    void findBetween_recurrenceUntil_stopsTheSeriesInclusive() {
        Event daily = event(1, "Course", at(2027, 1, 1), null, Recurrence.DAILY, at(2027, 1, 3).toLocalDate().atStartOfDay());
        when(eventRepository.findCandidatesBetween(any(), any())).thenReturn(List.of(daily));

        List<EventOccurrenceDto> result = eventService.findBetween(LocalDate.of(2027, 1, 1), LocalDate.of(2027, 1, 31));

        assertEquals(List.of(at(2027, 1, 1), at(2027, 1, 2), at(2027, 1, 3)), starts(result));
    }

    @Test
    void findBetween_yearlyEventStartedYearsAgo_returnsOnlyThisYear() {
        Event birthday = event(1, "Birthday", at(1990, 5, 20), null, Recurrence.YEARLY, null);
        when(eventRepository.findCandidatesBetween(any(), any())).thenReturn(List.of(birthday));

        List<EventOccurrenceDto> result = eventService.findBetween(LocalDate.of(2027, 1, 1), LocalDate.of(2027, 12, 31));

        assertEquals(List.of(at(2027, 5, 20)), starts(result));
    }

    @Test
    void findBetween_dailyEventStartedLongAgo_skipsAheadToRange() {
        Event daily = event(1, "Walk", at(2000, 1, 1), null, Recurrence.DAILY, null);
        when(eventRepository.findCandidatesBetween(any(), any())).thenReturn(List.of(daily));

        List<EventOccurrenceDto> result = eventService.findBetween(LocalDate.of(2027, 3, 1), LocalDate.of(2027, 3, 2));

        assertEquals(List.of(at(2027, 3, 1), at(2027, 3, 2)), starts(result));
    }

    @Test
    void findBetween_longOccurrenceStartedBeforeRange_isIncluded() {
        Event trip = event(1, "Trip", at(2027, 1, 28), at(2027, 2, 3), Recurrence.NONE, null);
        when(eventRepository.findCandidatesBetween(any(), any())).thenReturn(List.of(trip));

        List<EventOccurrenceDto> result = eventService.findBetween(LocalDate.of(2027, 2, 1), LocalDate.of(2027, 2, 28));

        assertEquals(List.of(at(2027, 1, 28)), starts(result));
    }

    @Test
    void findBetween_repeatingEventLongerThanItsInterval_includesEveryOccurrenceStillRunning() {
        Event daily = event(1, "Shift", at(2027, 1, 1), at(2027, 1, 4), Recurrence.DAILY, null);
        when(eventRepository.findCandidatesBetween(any(), any())).thenReturn(List.of(daily));

        List<EventOccurrenceDto> result = eventService.findBetween(LocalDate.of(2027, 1, 10), LocalDate.of(2027, 1, 10));

        assertEquals(List.of(at(2027, 1, 7), at(2027, 1, 8), at(2027, 1, 9), at(2027, 1, 10)), starts(result));
    }

    @Test
    void findBetween_mixedEvents_sortedByOccurrenceStart() {
        Event weekly = event(1, "Football", at(2027, 1, 4), null, Recurrence.WEEKLY, null);
        Event single = event(2, "Dentist", at(2027, 1, 6), null, Recurrence.NONE, null);
        when(eventRepository.findCandidatesBetween(any(), any())).thenReturn(List.of(weekly, single));

        List<EventOccurrenceDto> result = eventService.findBetween(LocalDate.of(2027, 1, 1), LocalDate.of(2027, 1, 12));

        assertEquals(List.of(at(2027, 1, 4), at(2027, 1, 6), at(2027, 1, 11)), starts(result));
        assertEquals(List.of(1, 2, 1), result.stream().map(o -> o.event().id()).toList());
    }

    // findUpcoming

    @Test
    void findUpcoming_zeroDays_throws() {
        assertThrows(ValidationException.class, () -> eventService.findUpcoming(0));
        verifyNoInteractions(eventRepository);
    }

    @Test
    void findUpcoming_returnsOccurrencesWithinNextDays() {
        LocalDateTime tomorrow = LocalDateTime.now().plusDays(1).plusHours(1);
        Event daily = event(1, "Walk", tomorrow, null, Recurrence.DAILY, null);
        when(eventRepository.findCandidatesBetween(any(), any())).thenReturn(List.of(daily));

        List<EventOccurrenceDto> result = eventService.findUpcoming(7);

        assertEquals(6, result.size());
        assertEquals(tomorrow, result.getFirst().startsAt());
        assertTrue(result.getLast().startsAt().isBefore(LocalDateTime.now().plusDays(7)));
    }
}
