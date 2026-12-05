package com.cliagenda.note.dto;

public class UpdateNoteDto {
    private final Integer id;
    private final int idTask;
    private final String title;
    private final String description;
    private final String tag;
    private final boolean isImportant;

    public UpdateNoteDto(Integer id, int idTask, String title, String description, String tag, boolean isImportant) {
        this.id = id;
        this.idTask = idTask;
        this.title = title;
        this.description = description;
        this.tag = tag;
        this.isImportant = isImportant;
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
}
