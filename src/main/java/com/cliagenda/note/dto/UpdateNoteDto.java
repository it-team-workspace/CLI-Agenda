package com.cliagenda.note.dto;

public record UpdateNoteDto(Integer id, Integer idTask, String title, String description, String tag,
                            boolean important) { }
