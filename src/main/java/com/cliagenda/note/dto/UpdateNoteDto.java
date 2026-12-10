package com.cliagenda.note.dto;

public record UpdateNoteDto(Integer id, int idTask, String title, String description, String tag,
                            boolean important) { }
