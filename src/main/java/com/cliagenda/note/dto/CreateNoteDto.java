package com.cliagenda.note.dto;

public record CreateNoteDto(int idTask, String title, String description, String tag, boolean important) { }
