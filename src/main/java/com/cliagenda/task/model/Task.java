package com.cliagenda.task.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;

public class Task {
    private static final int MAX_TITLE_LENGTH = 100;
    private static final int MAX_DESCRIPTION_LENGTH = 1000;

    private final Integer id;
    private Integer idEvent;
    private String title;
    private String description;
    private Priority priority;
    private LocalDate dueDate;
    private LocalDateTime completedAt;
    private final LocalDateTime createdAt;
    private final LocalDateTime updatedAt;

    private Task(Integer id, Integer idEvent, String title, String description, Priority priority,
                 LocalDate dueDate, LocalDateTime completedAt,
                 LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.idEvent = validateIdEvent(idEvent);
        this.title = validateTitle(title);
        this.description = validateDescription(description);
        this.priority = (priority != null) ? priority : Priority.NONE;
        this.dueDate = dueDate;
        this.completedAt = completedAt;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public static Task createTask(Integer idEvent, String title, String description,
                                  Priority priority, LocalDate dueDate) {
        return new Task(null, idEvent, title, description, priority,
                validateDueDate(dueDate), null, null, null);
    }

    public static Task fromDatabase(Integer id, Integer idEvent, String title, String description,
                                    Priority priority, LocalDate dueDate, LocalDateTime completedAt,
                                    LocalDateTime createdAt, LocalDateTime updatedAt) {
        return new Task(id, idEvent, title, description, priority, dueDate, completedAt, createdAt, updatedAt);
    }

    public void markAsCompleted() {
        if (this.completedAt == null) {
            this.completedAt = LocalDateTime.now();
        }
    }

    public void markAsPending() {
        this.completedAt = null;
    }

    public boolean isCompleted() {
        return this.completedAt != null;
    }

    public Integer getId() {
        return id;
    }

    public Integer getIdEvent() {
        return idEvent;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public Priority getPriority() {
        return priority;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public LocalDateTime getCompletedAt() {
        return completedAt;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setIdEvent(Integer idEvent) {
        this.idEvent = validateIdEvent(idEvent);
    }

    public void setTitle(String title) {
        this.title = validateTitle(title);
    }

    public void setDescription(String description) {
        this.description = validateDescription(description);
    }

    public void setPriority(Priority priority) {
        this.priority = (priority != null) ? priority : Priority.NONE;
    }

    public void setDueDate(LocalDate dueDate) {
        if (!Objects.equals(this.dueDate, dueDate)) {
            validateDueDate(dueDate);
        }
        this.dueDate = dueDate;
    }

    private static Integer validateIdEvent(Integer idEvent) {
        if (idEvent != null && idEvent <= 0) {
            throw new IllegalArgumentException("Event id must be a positive number");
        }
        return idEvent;
    }

    private static String validateTitle(String title) {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Title cannot be empty");
        }
        String stripped = title.strip();
        if (stripped.length() > MAX_TITLE_LENGTH) {
            throw new IllegalArgumentException("Title cannot exceed " + MAX_TITLE_LENGTH + " characters");
        }
        return stripped;
    }

    private static String validateDescription(String description) {
        if (description != null && description.length() > MAX_DESCRIPTION_LENGTH) {
            throw new IllegalArgumentException(
                    "Description cannot exceed " + MAX_DESCRIPTION_LENGTH + " characters");
        }
        return description;
    }

    private static LocalDate validateDueDate(LocalDate dueDate) {
        if (dueDate != null && dueDate.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Due date cannot be earlier than today");
        }
        return dueDate;
    }
}
