
package com.cliagenda.note.model;

import java.time.LocalDateTime;

public class Note {

    private Integer id;
    private String tittle;
    private String description;
    private String tag;
    private boolean isImportant;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    private Note(String tittle, String description, String tag, boolean isImportant) {
        this.tittle = tittle;
        this.description = description;
        this.tag = tag;
        this.isImportant = isImportant;
    }

    public static Note createNote(String tittle, String description, String tag, boolean is_important, LocalDateTime created_at, LocalDateTime updated_at) {
        return new Note(tittle, description, tag, is_important);
    }

    public Integer getId() {
        return id;
    }

    public String getTittle() {
        return tittle;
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

    public void setTitle(String tittle) {
        this.tittle = tittle;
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
