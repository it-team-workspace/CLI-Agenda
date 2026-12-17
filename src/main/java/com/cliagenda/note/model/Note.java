package com.cliagenda.note.model;
import java.time.LocalDateTime;

public class Note {

    private final Integer id;
    private Integer idTask;
    private String title;
    private String description;
    private String tag;
    private boolean isImportant;
    private final LocalDateTime createdAt;
    private final LocalDateTime updatedAt;

    private Note(Integer id, Integer idTask, String title, String description, String tag, boolean isImportant, LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.idTask = idTask;
        this.title = title;
        this.description = description;
        this.tag = tag;
        this.isImportant = isImportant;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public static Note createNote(Integer idTask, String title, String description, String tag, boolean isImportant) {
        return new Note(null, idTask, title, description, tag, isImportant, null, null);
    }

    public static Note createFromDatabase(Integer id, Integer idTask, String title, String description, String tag, boolean isImportant, LocalDateTime createdAt, LocalDateTime updatedAt) {
        return new Note(id, idTask, title, description, tag, isImportant, createdAt,  updatedAt);
    }

    public Integer getId() {
        return id;
    }

    public Integer getIdTask() {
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

    public void markAsImportant() {
        this.isImportant = true;
    }

    public void markAsNotImportant(){
        this.isImportant = false;
    }
}