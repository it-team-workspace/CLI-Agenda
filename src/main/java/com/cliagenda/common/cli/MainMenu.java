package com.cliagenda.common.cli;

import com.cliagenda.event.cli.EventMenu;
import com.cliagenda.event.repository.EventRepositoryImpl;
import com.cliagenda.event.service.EventService;
import com.cliagenda.event.service.EventServiceImpl;
import com.cliagenda.note.cli.NoteMenu;
import com.cliagenda.note.repository.NoteRepositoryImpl;
import com.cliagenda.note.service.NoteService;
import com.cliagenda.note.service.NoteServiceImpl;
import com.cliagenda.task.cli.TaskMenu;
import com.cliagenda.task.repository.TaskRepositoryImpl;
import com.cliagenda.task.service.TaskService;
import com.cliagenda.task.service.TaskServiceImpl;

import java.util.Scanner;

public class MainMenu {
        private static final String MENU = """
                
                ======== CLI AGENDA ========
                 1. Events
                 2. Tasks
                 3. Notes
                 0. Exit
                ============================""";

        private final Scanner scanner;
        private final ConsoleReader reader;

    public MainMenu(Scanner scanner) {
            this.scanner = scanner;
            this.reader = new ConsoleReader(scanner);
        }

        public void run () {
            boolean running = true;
            while (running) {
                System.out.println(MENU);
                int option = reader.readInt("Choose an option");
                running = handle(option);
            }
            System.out.println("Goodbye!");
        }

        private boolean handle ( int option){
            switch (option) {
                case 1 -> openEvents();
                case 2 -> openTasks();
                case 3 -> openNotes();
                case 0 -> {
                    return false;
                }
                default -> System.out.println("Unknown option, try again.");
            }
            return true;
        }

        private void openEvents () {
            EventService eventService = new EventServiceImpl(new EventRepositoryImpl());
            TaskService taskService = new TaskServiceImpl(new TaskRepositoryImpl(), new EventRepositoryImpl());
            new EventMenu(eventService, taskService, scanner).run();
        }

        private void openTasks () {
            TaskService taskService = new TaskServiceImpl(new TaskRepositoryImpl(), new EventRepositoryImpl());
            new TaskMenu(taskService, scanner).run();
        }

        private void openNotes () {
            NoteService noteService = new NoteServiceImpl(new NoteRepositoryImpl());
            new NoteMenu(noteService, scanner).run();
        }
    }
