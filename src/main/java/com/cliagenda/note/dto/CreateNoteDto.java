package com.cliagenda.note.dto;

public class CreateNoteDto {
    private final int idTask;
    private final String title;
    private final String description;
    private final String tag;
    private final boolean isImportant;

    public CreateNoteDto(int idTask, String title, String description, String tag, boolean isImportant) {
        this.idTask = idTask;
        this.title = title;
        this.description = description;
        this.tag = tag;
        this.isImportant = isImportant;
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
