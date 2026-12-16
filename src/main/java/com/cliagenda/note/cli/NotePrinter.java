package com.cliagenda.note.cli;

import com.cliagenda.note.dto.NoteDto;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

final class NotePrinter {
    private static final DateTimeFormatter DATE_TIME_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private static final String EMPTY = "-";

    void printList(List<NoteDto> notes) {
        if (notes.isEmpty()) {
            System.out.println("No notes found.");
            return;
        }
        notes.forEach(this::printSummary);
        System.out.println(notes.size() + " notes.");
    }

    void printSummary(NoteDto note) {
        System.out.printf("[%d] %s %s | tag: %s | task: %d%n",
                note.id(),
                note.important() ? "[!]" : "[ ]",
                note.title(),
                orEmpty(note.tag()),
                note.idTask());
    }

    void printDetail(NoteDto note) {
        System.out.println("----------------------------------------");
        System.out.println("Id:          " + note.id());
        System.out.println("Task id:     " + note.idTask());
        System.out.println("Title:       " + note.title());
        System.out.println("Description: " + orEmpty(note.description()));
        System.out.println("Tag:         " + orEmpty(note.tag()));
        System.out.println("Important:   " + (note.important() ? "Yes" : "No"));
        System.out.println("Created at:  " + format(note.createdAt()));
        System.out.println("Updated at:  " + format(note.updatedAt()));
        System.out.println("----------------------------------------");
    }

    private static String format(LocalDateTime dateTime) {
        return dateTime == null ? EMPTY : dateTime.format(DATE_TIME_FORMAT);
    }

    private static String orEmpty(String text) {
        return (text == null || text.isBlank()) ? EMPTY : text;
    }
}