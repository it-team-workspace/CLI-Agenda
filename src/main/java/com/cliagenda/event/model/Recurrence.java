package com.cliagenda.event.model;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

public enum Recurrence {
    NONE("None"),
    DAILY("Daily"),
    WEEKLY("Weekly"),
    MONTHLY("Monthly"),
    YEARLY("Yearly");

    private final String label;

    Recurrence(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    public LocalDateTime advance(LocalDateTime start, long repetitions) {
        return switch (this) {
            case NONE -> start;
            case DAILY -> start.plusDays(repetitions);
            case WEEKLY -> start.plusWeeks(repetitions);
            case MONTHLY -> start.plusMonths(repetitions);
            case YEARLY -> start.plusYears(repetitions);
        };
    }

    public long repetitionsBetween(LocalDateTime start, LocalDateTime end) {
        long repetitions = switch (this) {
            case NONE -> 0;
            case DAILY -> ChronoUnit.DAYS.between(start, end);
            case WEEKLY -> ChronoUnit.WEEKS.between(start, end);
            case MONTHLY -> ChronoUnit.MONTHS.between(start, end);
            case YEARLY -> ChronoUnit.YEARS.between(start, end);
        };

        return Math.max(0, repetitions);
    }
}
