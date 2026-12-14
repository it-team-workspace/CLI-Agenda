package com.cliagenda.event.dto;

import com.cliagenda.event.model.EventType;
import com.cliagenda.event.model.Recurrence;

import java.time.LocalDateTime;

public record EventDto(Integer id, String title, String description, EventType eventType,
                       LocalDateTime startsAt, LocalDateTime endsAt, String location,
                       Recurrence recurrence, LocalDateTime recurrenceUntil,
                       LocalDateTime createdAt, LocalDateTime updatedAt) { }
