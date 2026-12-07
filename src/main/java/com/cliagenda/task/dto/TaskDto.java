package com.cliagenda.task.dto;

import com.cliagenda.task.model.Priority;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record TaskDto(Integer id, Integer idEvent, String title, String description, Priority priority,
                      LocalDate dueDate, LocalDateTime completedAt, boolean completed,
                      LocalDateTime createdAt, LocalDateTime updatedAt) { }
