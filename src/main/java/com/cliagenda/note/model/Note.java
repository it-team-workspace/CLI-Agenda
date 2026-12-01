package com.cliagenda.note.model;

import java.time.LocalDateTime;

public class Note {

    private String title;
    private String description;
    private String tag;
    private boolean is_important;
    private LocalDateTime created_at;
    private LocalDateTime updated_at;

    public Note(String title, String description, String tag, boolean is_important, LocalDateTime created_at, LocalDateTime updated_at) {
        this.title = title;
        this.description = description;
        this.tag = tag;
        this.is_important = is_important;
        this.created_at = created_at;
        this.updated_at = updated_at;
    }


}