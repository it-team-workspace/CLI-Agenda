package com.cliagenda.note.model;

import java.time.LocalDateTime;

public class Note {

    private Integer id;
    private int idTask;
    private String title;
    private String description;
    private String tag;
    private boolean isImportant;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    private Note(int idTask, String title, String description, String tag, boolean isImportant) {
        this.idTask = idTask;
        this.title = title;
        this.description = description;
        this.tag = tag;
        this.isImportant = isImportant;
    }

    public static Note createNote(int idTask, String title, String description, String tag, boolean isImportant) {
        return new Note(idTask, title, description, tag, isImportant);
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

    public void setIdTask(int idTask) {
        this.idTask = idTask;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setTag(String tag) {
        this.tag = tag;
    }

    public void setImportant(boolean important) {
        this.isImportant = important;
    }
}
