package com.cliagenda.task.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class Task {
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
        this.idEvent = idEvent;
        this.title = title;
        this.description = description;
        this.priority = (priority != null) ? priority : Priority.NONE;
        this.dueDate = dueDate;
        this.completedAt = completedAt;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public static Task createTask(Integer idEvent, String title, String description,
                                  Priority priority, LocalDate dueDate) {
        return new Task(null, idEvent, title, description, priority, dueDate, null, null, null);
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

    public Integer getId() { return id; }
    public Integer getIdEvent() { return idEvent; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public Priority getPriority() { return priority; }
    public LocalDate getDueDate() { return dueDate; }
    public LocalDateTime getCompletedAt() { return completedAt; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }

    public void setIdEvent(Integer idEvent) { this.idEvent = idEvent; }
    public void setTitle(String title) { this.title = title; }
    public void setDescription(String description) { this.description = description; }
    public void setPriority(Priority priority) { this.priority = (priority != null) ? priority : Priority.NONE; }
    public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }
}
