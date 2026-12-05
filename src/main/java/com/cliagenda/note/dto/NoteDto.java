package com.cliagenda.note.dto;

import java.time.LocalDateTime;

public class NoteDto {
    private final Integer id;
    private final int idTask;
    private final String title;
    private final String description;
    private final String tag;
    private final boolean isImportant;
    private final LocalDateTime createdAt;
    private final LocalDateTime updatedAt;

    public NoteDto(Integer id, int idTask, String title, String description, String tag,
                   boolean isImportant, LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.idTask = idTask;
        this.title = title;
        this.description = description;
        this.tag = tag;
        this.isImportant = isImportant;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public Integer getId() {
        return id;
    }

    public int getIdTask() {
        return idTask;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public String getTag() {
        return tag;
    }

    public boolean getIsImportant() {
        return isImportant;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}
