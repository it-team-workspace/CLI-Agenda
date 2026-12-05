package com.cliagenda.task.dto;

import com.cliagenda.task.model.Priority;

import java.time.LocalDate;

public record UpdateTaskDto(Integer id, Integer idEvent, String title, String description, Priority priority,
                            LocalDate dueDate) { }
