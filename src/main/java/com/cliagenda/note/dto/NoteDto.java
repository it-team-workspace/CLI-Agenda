package com.cliagenda.note.dto;

import java.time.LocalDateTime;

public record NoteDto(Integer id, int idTask, String title, String description, String tag,
                      boolean important, LocalDateTime createdAt, LocalDateTime updatedAt) { }
