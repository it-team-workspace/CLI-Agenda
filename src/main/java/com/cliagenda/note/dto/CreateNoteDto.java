package com.cliagenda.note.dto;

public record CreateNoteDto(Integer idTask, String title, String description, String tag, boolean important) { }
