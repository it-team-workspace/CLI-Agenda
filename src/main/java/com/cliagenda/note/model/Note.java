
package com.cliagenda.note.model;

import java.time.LocalDateTime;

public class Note {

    private Integer id;
    private String title;
    private String description;
    private String tag;
    private boolean is_important;
    private final LocalDateTime created_at;
    private LocalDateTime updated_at;

    public Note(Integer id, String title, String description, String tag, boolean is_important, LocalDateTime created_at, LocalDateTime updated_at) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.tag = tag;
        this.is_important = is_important;
        this.created_at = created_at;
        this.updated_at = updated_at;
    }

    public Integer getId() {
        return id;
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

    public boolean is_important() {
        return is_important;
    }

    public LocalDateTime getCreated_at() {
        return created_at;
    }

    public LocalDateTime getUpdated_at() {
        return updated_at;
    }

    public void setId(Integer id) {
        this.id = id;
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

    public void setIs_important(boolean is_important) {
        this.is_important = is_important;
    }

    public void setUpdated_at(LocalDateTime updated_at) {
        this.updated_at = updated_at;
    }
}
