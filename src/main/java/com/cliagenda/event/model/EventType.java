package com.cliagenda.event.model;

public enum EventType {
    BIRTHDAY("Birthday"),
    REMINDER("Reminder"),
    APPOINTMENT("Appointment"),
    OTHER("Other");

    private final String label;

    EventType(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
