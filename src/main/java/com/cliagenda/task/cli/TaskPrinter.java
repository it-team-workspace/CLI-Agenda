package com.cliagenda.task.cli;

import com.cliagenda.task.dto.TaskDto;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

final class TaskPrinter {
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter DATE_TIME_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private static final String EMPTY = "-";

    void printList(List<TaskDto> tasks) {
        if (tasks.isEmpty()) {
            System.out.println("No tasks found.");
            return;
        }
        tasks.forEach(this::printSummary);
        System.out.println(tasks.size() + " task(s).");
    }

    void printSummary(TaskDto task) {
        System.out.printf("[%d] %s %s | %s | due: %s%n",
                task.id(),
                task.completed() ? "[x]" : "[ ]",
                task.title(),
                task.priority().getLabel(),
                format(task.dueDate()));
    }

    void printDetail(TaskDto task) {
        System.out.println("----------------------------------------");
        System.out.println("Id:           " + task.id());
        System.out.println("Title:        " + task.title());
        System.out.println("Description:  " + orEmpty(task.description()));
        System.out.println("Priority:     " + task.priority().getLabel());
        System.out.println("Due date:     " + format(task.dueDate()));
        System.out.println("Status:       " + (task.completed() ? "Completed" : "Pending"));
        System.out.println("Completed at: " + format(task.completedAt()));
        System.out.println("Event id:     " + (task.idEvent() == null ? EMPTY : task.idEvent()));
        System.out.println("Created at:   " + format(task.createdAt()));
        System.out.println("Updated at:   " + format(task.updatedAt()));
        System.out.println("----------------------------------------");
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
