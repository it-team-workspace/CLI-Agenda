package com.cliagenda.event.dto;

import java.time.LocalDateTime;

public record EventOccurrenceDto(EventDto event, LocalDateTime startsAt, LocalDateTime endsAt) { }
