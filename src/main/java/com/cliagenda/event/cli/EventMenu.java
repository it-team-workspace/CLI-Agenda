package com.cliagenda.event.cli;

import com.cliagenda.common.cli.ConsoleMessages;
import com.cliagenda.common.cli.ConsoleReader;
import com.cliagenda.common.exception.DataAccessException;
import com.cliagenda.common.exception.ValidationException;
import com.cliagenda.event.dto.CreateEventDto;
import com.cliagenda.event.dto.EventDto;
import com.cliagenda.event.dto.UpdateEventDto;
import com.cliagenda.event.model.EventType;
import com.cliagenda.event.model.Recurrence;
import com.cliagenda.event.service.EventService;
import com.cliagenda.task.service.TaskService;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.NoSuchElementException;
import java.util.Scanner;

public class EventMenu {
    private static final String MENU = """

            ========== EVENTS ==========
             1. Create event
             2. Show event detail
             3. Show event tasks
             4. List all events
             5. List events between dates
             6. List upcoming events
             7. Search events by title
             8. Search events by location
             9. Update event
            10. Delete event
             0. Back
            ============================""";

    private final EventService eventService;
    private final TaskService taskService;
    private final ConsoleReader reader;
    private final EventPrinter printer;

    public EventMenu(EventService eventService, TaskService taskService, Scanner scanner) {
        this.eventService = eventService;
        this.taskService = taskService;
        this.reader = new ConsoleReader(scanner);
        this.printer = new EventPrinter();
    }

    public void run() {
        boolean running = true;
        while (running) {
            System.out.println(MENU);
            int option = reader.readInt("Choose an option");
            running = handle(option);
        }
    }

    private boolean handle(int option) {
        try {
            switch (option) {
                case 1 -> create();
                case 2 -> showDetail();
                case 3 -> showTasks();
                case 4 -> printer.printList(eventService.findAll());
                case 5 -> listBetweenDates();
                case 6 -> listUpcoming();
                case 7 -> printer.printList(eventService.findByTitle(reader.readText("Text to search")));
                case 8 -> printer.printList(eventService.findByLocation(reader.readText("Text to search")));
                case 9 -> update();
                case 10 -> delete();
                case 0 -> {
                    return false;
                }
                default -> System.out.println("Unknown option, try again.");
            }
        } catch (ValidationException | IllegalArgumentException | NoSuchElementException e) {
            ConsoleMessages.printError(e.getMessage());
        } catch (DataAccessException e) {
            ConsoleMessages.printError("Database error: " + e.getMessage());
        }
        return true;
    }

    private void create() {
        String title = reader.readText("Title");
        String description = reader.readOptionalText("Description (Enter to skip)");
        EventType eventType = readOptionalEventType();
        LocalDateTime startsAt = reader.readDateTime("Starts at", LocalDateTime.now());
        LocalDateTime endsAt = reader.readOptionalDateTimeAfter("Ends at", startsAt);
        String location = reader.readOptionalText("Location (Enter to skip)");
        Recurrence recurrence = readOptionalRecurrence();
        LocalDateTime recurrenceUntil = null;
        if (recurrence != Recurrence.NONE) {
            recurrenceUntil = toDateTime(reader.readOptionalDate("Repeat until (forever if skipped)",
                    startsAt.toLocalDate()));
        }

        CreateEventDto dto = new CreateEventDto(title, description, eventType, startsAt, endsAt, location,
                recurrence, recurrenceUntil);

        printResult("Event created.", eventService.create(dto));
    }

    private void showDetail() {
        printer.printDetail(eventService.findById(readEventId()));
    }

    private void showTasks() {
        EventDto event = eventService.findById(readEventId());
        printer.printSummary(event);
        printer.printTasks(taskService.findByEventId(event.id()));
    }

    private void listBetweenDates() {
        LocalDate from = reader.readDate("From");
        LocalDate to = reader.readDate("To");
        printer.printOccurrences(eventService.findBetween(from, to));
    }

    private void listUpcoming() {
        int days = reader.readInt("Number of days ahead");
        printer.printOccurrences(eventService.findUpcoming(days));
    }

    private void update() {
        EventDto current = eventService.findById(readEventId());
        printer.printDetail(current);

        String title = reader.readTextOrKeep("Title", current.title());
        String description = reader.readOptionalTextOrKeep("Description", current.description());
        int typeIndex = reader.readOptionOrKeep("Type", eventTypeLabels(), current.eventType().ordinal());
        EventType eventType = EventType.values()[typeIndex];
        LocalDateTime startsAt = reader.readDateTimeOrKeep("Starts at", current.startsAt(), LocalDateTime.now());
        LocalDateTime endsAt = reader.readOptionalDateTimeAfterOrKeep("Ends at", current.endsAt(), startsAt);
        String location = reader.readOptionalTextOrKeep("Location", current.location());
        int recurrenceIndex = reader.readOptionOrKeep("Repeats", recurrenceLabels(), current.recurrence().ordinal());
        Recurrence recurrence = Recurrence.values()[recurrenceIndex];
        LocalDateTime recurrenceUntil = null;
        if (recurrence != Recurrence.NONE) {
            LocalDate currentUntil = current.recurrenceUntil() == null ? null : current.recurrenceUntil().toLocalDate();
            recurrenceUntil = toDateTime(reader.readOptionalDateOrKeep("Repeat until", currentUntil,
                    startsAt.toLocalDate()));
        }

        UpdateEventDto dto = new UpdateEventDto(current.id(), title, description, eventType, startsAt, endsAt,
                location, recurrence, recurrenceUntil);

        printResult("Event updated.", eventService.update(dto));
    }

    private void delete() {
        int id = readEventId();
        printer.printSummary(eventService.findById(id));
        if (reader.confirm("Delete this event and its tasks and notes?")) {
            eventService.delete(id);
            System.out.println("Event deleted.");
        } else {
            System.out.println("Deletion cancelled.");
        }
    }

    private int readEventId() {
        return reader.readInt("Event id");
    }

    private EventType readOptionalEventType() {
        int index = reader.readOptionalOption(
                "Type (Enter for " + EventType.OTHER.getLabel() + ")", eventTypeLabels());
        if (index == -1) {
            return EventType.OTHER;
        }

        return EventType.values()[index];
    }

    private Recurrence readOptionalRecurrence() {
        int index = reader.readOptionalOption(
                "Repeats (Enter for " + Recurrence.NONE.getLabel() + ")", recurrenceLabels());
        if (index == -1) {
            return Recurrence.NONE;
        }

        return Recurrence.values()[index];
    }

    private String[] eventTypeLabels() {
        return Arrays.stream(EventType.values())
                .map(EventType::getLabel)
                .toArray(String[]::new);
    }

    private String[] recurrenceLabels() {
        return Arrays.stream(Recurrence.values())
                .map(Recurrence::getLabel)
                .toArray(String[]::new);
    }

    private static LocalDateTime toDateTime(LocalDate date) {
        return date == null ? null : date.atStartOfDay();
    }

    private void printResult(String message, EventDto event) {
        System.out.println(message);
        printer.printDetail(event);
    }
}
