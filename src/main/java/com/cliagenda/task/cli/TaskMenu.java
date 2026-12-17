package com.cliagenda.task.cli;

import com.cliagenda.common.cli.ConsoleMessages;
import com.cliagenda.common.cli.ConsoleReader;
import com.cliagenda.common.exception.DataAccessException;
import com.cliagenda.task.dto.CreateTaskDto;
import com.cliagenda.task.dto.TaskDto;
import com.cliagenda.task.dto.UpdateTaskDto;
import com.cliagenda.task.model.Priority;
import com.cliagenda.task.service.TaskService;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.NoSuchElementException;
import java.util.Scanner;

public class TaskMenu {
    private static final String MENU = """

            ========== TASKS ==========
             1. Create task
             2. Show task detail
             3. List all tasks
             4. List pending tasks
             5. List completed tasks
             6. List tasks by priority
             7. List tasks by due date range
             8. List overdue tasks
             9. Search tasks by title
            10. Update task
            11. Mark task as completed
            12. Mark task as pending
            13. Delete task
            14. Delete all completed tasks
             0. Back
            ===========================""";

    private final TaskService taskService;
    private final ConsoleReader reader;
    private final TaskPrinter printer;

    public TaskMenu(TaskService taskService, Scanner scanner) {
        this.taskService = taskService;
        this.reader = new ConsoleReader(scanner);
        this.printer = new TaskPrinter();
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
                case 3 -> printer.printList(taskService.findAll());
                case 4 -> printer.printList(taskService.findPending());
                case 5 -> printer.printList(taskService.findCompleted());
                case 6 -> printer.printList(taskService.findByPriority(readPriority()));
                case 7 -> listByDueDateRange();
                case 8 -> printer.printList(taskService.findOverdue());
                case 9 -> printer.printList(taskService.findByTitle(reader.readText("Text to search")));
                case 10 -> update();
                case 11 -> printResult("Task marked as completed.", taskService.markAsCompleted(readTaskId()));
                case 12 -> printResult("Task marked as pending.", taskService.markAsPending(readTaskId()));
                case 13 -> delete();
                case 14 -> deleteCompleted();
                case 0 -> {
                    return false;
                }
                default -> System.out.println("Unknown option, try again.");
            }
        } catch (IllegalArgumentException | NoSuchElementException e) {
            ConsoleMessages.printError(e.getMessage());
        } catch (DataAccessException e) {
            ConsoleMessages.printError("Database error: " + e.getMessage());
        }
        return true;
    }

    private void create() {
        String title = reader.readText("Title");
        String description = reader.readOptionalText("Description (Enter to skip)");
        int priorityIndex = reader.readOptionalOption(
                "Priority (Enter for " + Priority.NONE.getLabel() + ")", priorityLabels());
        Priority priority = null;
        if (priorityIndex != -1) {
            priority = Priority.values()[priorityIndex];
        }
        LocalDate dueDate = reader.readOptionalDate("Due date", LocalDate.now());
        Integer idEvent = reader.readOptionalInt("Event id (Enter for none)");

        TaskDto created = taskService.create(new CreateTaskDto(idEvent, title, description, priority, dueDate));
        printResult("Task created.", created);
    }

    private void showDetail() {
        printer.printDetail(taskService.findById(readTaskId()));
    }

    private void listByDueDateRange() {
        LocalDate from = reader.readDate("From");
        LocalDate to = reader.readDate("To");
        printer.printList(taskService.findByDueDateBetween(from, to));
    }

    private void update() {
        TaskDto current = taskService.findById(readTaskId());
        printer.printDetail(current);

        Integer idEvent = reader.readOptionalIntOrKeep("Event id", current.idEvent());
        String title = reader.readTextOrKeep("Title", current.title());
        String description = reader.readOptionalTextOrKeep("Description", current.description());
        int priorityIndex = reader.readOptionOrKeep("Priority", priorityLabels(), current.priority().ordinal());
        Priority priority = Priority.values()[priorityIndex];
        LocalDate dueDate = reader.readOptionalDateOrKeep("Due date", current.dueDate(), LocalDate.now());

        UpdateTaskDto dto = new UpdateTaskDto(current.id(), idEvent, title, description, priority, dueDate);

        printResult("Task updated.", taskService.update(dto));
    }

    private void delete() {
        int id = readTaskId();
        printer.printSummary(taskService.findById(id));
        if (reader.confirm("Delete this task and its notes?")) {
            taskService.delete(id);
            System.out.println("Task deleted.");
        } else {
            System.out.println("Deletion cancelled.");
        }
    }

    private void deleteCompleted() {
        if (reader.confirm("Delete ALL completed tasks and their notes?")) {
            int deleted = taskService.deleteCompleted();
            System.out.println(deleted + " completed task(s) deleted.");
        } else {
            System.out.println("Deletion cancelled.");
        }
    }

    private int readTaskId() {
        return reader.readInt("Task id");
    }

    private Priority readPriority() {
        int index = reader.readOption("Priority", priorityLabels());

        return Priority.values()[index];
    }

    private String[] priorityLabels() {
        return Arrays.stream(Priority.values())
                .map(Priority::getLabel)
                .toArray(String[]::new);
    }

    private void printResult(String message, TaskDto task) {
        System.out.println(message);
        printer.printDetail(task);
    }
}
