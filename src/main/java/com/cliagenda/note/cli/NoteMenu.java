package com.cliagenda.note.cli;

import com.cliagenda.common.cli.ConsoleMessages;
import com.cliagenda.common.cli.ConsoleReader;
import com.cliagenda.common.exception.DataAccessException;
import com.cliagenda.common.exception.ValidationException;
import com.cliagenda.note.dto.CreateNoteDto;
import com.cliagenda.note.dto.NoteDto;
import com.cliagenda.note.dto.UpdateNoteDto;
import com.cliagenda.note.service.NoteService;

import java.time.LocalDate;
import java.util.NoSuchElementException;
import java.util.Scanner;

public class NoteMenu {
    private static final String MENU = """

            ========== NOTES ==========
             1. Create note
             2. Show note detail
             3. List all notes
             4. List important notes
             5. Update note
             6. Delete note
             7. Mark note as important
             8. Mark note as not important
             9. Tag note
            10. Search notes by tag
            11. Search notes by keyword
            12. Search notes by creation date
             0. Back
            ===========================""";

    private static final String[] YES_NO = {"No", "Yes"};

    private final NoteService noteService;
    private final ConsoleReader reader;
    private final NotePrinter printer;

    public NoteMenu(NoteService noteService, Scanner scanner) {
        this.noteService = noteService;
        this.reader = new ConsoleReader(scanner);
        this.printer = new NotePrinter();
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
                case 2 -> printer.printDetail(noteService.findById(readNoteId()));
                case 3 -> printer.printList(noteService.findAll());
                case 4 -> printer.printList(noteService.findImportant());
                case 5 -> update();
                case 6 -> delete();
                case 7 -> printResult("Note marked as important.", noteService.markAsImportant(readNoteId()));
                case 8 -> printResult("Note marked as not important.", noteService.markAsNotImportant(readNoteId()));
                case 9 -> tag();
                case 10 -> printer.printList(noteService.findByTag(reader.readText("Tag to search")));
                case 11 -> printer.printList(noteService.findByKeyword(reader.readText("Keyword to search")));
                case 12 -> searchByCreatedDate();
                case 0 -> {
                    return false;
                }
                default -> System.out.println("Unknown option, try again.");
            }
        } catch (ValidationException | NoSuchElementException e) {
            ConsoleMessages.printError(e.getMessage());
        } catch (DataAccessException e) {
            ConsoleMessages.printError("Database error: " + e.getMessage());
        }
        return true;
    }

    private void create() {
        Integer idTask = reader.readOptionalInt("Task id");
        String title = reader.readText("Title");
        String description = reader.readOptionalText("Description (Enter to skip)");
        String tag = reader.readOptionalText("Tag (Enter to skip)");
        boolean important = reader.confirm("Mark as important?");

        NoteDto created = noteService.create(new CreateNoteDto(idTask, title, description, tag, important));
        printResult("Note saved.", created);
    }

    private void update() {
        NoteDto current = noteService.findById(readNoteId());
        printer.printDetail(current);

        String title = reader.readTextOrKeep("Title", current.title());
        String description = reader.readOptionalTextOrKeep("Description", current.description());
        String tag = reader.readOptionalTextOrKeep("Tag", current.tag());
        int importantIndex = reader.readOptionOrKeep("Important", YES_NO, current.important() ? 1 : 0);
        boolean important = importantIndex == 1;

        UpdateNoteDto dto = new UpdateNoteDto(current.id(), current.idTask(), title, description, tag, important);

        printResult("Note updated.", noteService.update(dto));
    }

    private void delete() {
        int id = readNoteId();
        printer.printSummary(noteService.findById(id));
        if (reader.confirm("Delete this note?")) {
            noteService.deleteById(id);
            System.out.println("Note deleted.");
        } else {
            System.out.println("Deletion cancelled.");
        }
    }

    private void tag() {
        int id = readNoteId();
        String tag = reader.readText("Tag");
        printResult("Note tagged.", noteService.tagNote(id, tag));
    }

    private void searchByCreatedDate() {
        LocalDate date = reader.readDate("Creation date");
        printer.printList(noteService.findByCreatedDate(date));
    }

    private int readNoteId() {
        return reader.readInt("Note id");
    }

    private void printResult(String message, NoteDto note) {
        System.out.println(message);
        printer.printDetail(note);
    }
}