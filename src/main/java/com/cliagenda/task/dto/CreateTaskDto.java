package com.cliagenda.task.dto;

import com.cliagenda.task.model.Priority;

import java.time.LocalDate;

public record CreateTaskDto(Integer idEvent, String title, String description, Priority priority,
                            LocalDate dueDate) { }
