
package com.cliagenda.note.model;

import java.time.LocalDateTime;

public class Note {

    private Integer id;
    private String tittle;
    private String description;
    private String tag;
    private boolean is_important;
    private LocalDateTime created_at;
    private LocalDateTime updated_at;

    private Note(Integer id, String tittle, String description, String tag, boolean is_important) {
        this.id = id;
        this.tittle = tittle;
        this.description = description;
        this.tag = tag;
        this.is_important = is_important;
    }

    public static Note createNote(Integer id, String tittle, String description, String tag, boolean is_important, LocalDateTime created_at, LocalDateTime updated_at) {
        return new Note(null, tittle, description, tag, is_important);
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

    public boolean is_important() {
        return is_important;
    }

    public LocalDateTime getCreated_at() {
        return created_at;
    }

    public LocalDateTime getUpdated_at() {
        return updated_at;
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

    public void setIs_important(boolean is_important) {
        this.is_important = is_important;
    }
}
