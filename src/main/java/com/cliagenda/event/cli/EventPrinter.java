package com.cliagenda.event.cli;

import com.cliagenda.event.dto.EventDto;
import com.cliagenda.event.dto.EventOccurrenceDto;
import com.cliagenda.event.model.Recurrence;
import com.cliagenda.task.dto.TaskDto;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

final class EventPrinter {
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter DATE_TIME_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private static final String EMPTY = "-";

    void printList(List<EventDto> events) {
        if (events.isEmpty()) {
            System.out.println("No events found.");
            return;
        }
        events.forEach(this::printSummary);
        System.out.println(events.size() + " event(s).");
    }

    void printOccurrences(List<EventOccurrenceDto> occurrences) {
        if (occurrences.isEmpty()) {
            System.out.println("No events found.");
            return;
        }
        occurrences.forEach(this::printOccurrence);
        System.out.println(occurrences.size() + " occurrence(s).");
    }

    void printTasks(List<TaskDto> tasks) {
        if (tasks.isEmpty()) {
            System.out.println("This event has no tasks.");
            return;
        }
        for (TaskDto task : tasks) {
            System.out.printf("  [%d] %s %s | %s | due: %s%n",
                    task.id(),
                    task.completed() ? "[x]" : "[ ]",
                    task.title(),
                    task.priority().getLabel(),
                    format(task.dueDate()));
        }
        System.out.println(tasks.size() + " task(s).");
    }

    void printSummary(EventDto event) {
        System.out.printf("[%d] %s | %s | starts: %s | repeats: %s%n",
                event.id(),
                event.title(),
                event.eventType().getLabel(),
                format(event.startsAt()),
                event.recurrence().getLabel());
    }

    void printDetail(EventDto event) {
        System.out.println("----------------------------------------");
        System.out.println("Id:           " + event.id());
        System.out.println("Title:        " + event.title());
        System.out.println("Description:  " + orEmpty(event.description()));
        System.out.println("Type:         " + event.eventType().getLabel());
        System.out.println("Starts at:    " + format(event.startsAt()));
        System.out.println("Ends at:      " + format(event.endsAt()));
        System.out.println("Location:     " + orEmpty(event.location()));
        System.out.println("Repeats:      " + event.recurrence().getLabel());
        if (event.recurrence() != Recurrence.NONE) {
            System.out.println("Until:        " +formatRecurrenceUntil(event.recurrenceUntil()));
        }
        System.out.println("Created at:   " + format(event.createdAt()));
        System.out.println("Updated at:   " + format(event.updatedAt()));
        System.out.println("----------------------------------------");
    }

    private void printOccurrence(EventOccurrenceDto occurrence) {
        EventDto event = occurrence.event();
        String ends = occurrence.endsAt() == null ? "" : " to " + format(occurrence.endsAt());
        String repeats = event.recurrence() == Recurrence.NONE ? "" : " (" + event.recurrence().getLabel() + ")";

        System.out.printf("%s%s | [%d] %s | %s%s%n",
                format(occurrence.startsAt()),
                ends,
                event.id(),
                event.title(),
                event.eventType().getLabel(),
                repeats);
    }

    private static String formatRecurrenceUntil(LocalDateTime recurrenceUntil) {
        return recurrenceUntil == null ? "No end date" : format(recurrenceUntil.toLocalDate());
    }

    private static String format(LocalDate date) {
        return date == null ? EMPTY : date.format(DATE_FORMAT);
    }

    private static String format(LocalDateTime dateTime) {
        return dateTime == null ? EMPTY : dateTime.format(DATE_TIME_FORMAT);
    }

    private static String orEmpty(String text) {
        return (text == null || text.isBlank()) ? EMPTY : text;
    }
}
