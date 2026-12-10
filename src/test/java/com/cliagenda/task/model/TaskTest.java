package com.cliagenda.task.model;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TaskTest {

    private static final LocalDate TODAY = LocalDate.now();
    private static final LocalDate YESTERDAY = TODAY.minusDays(1);
    private static final LocalDateTime CREATED_AT = LocalDateTime.now().minusDays(10);

    private Task expiredTaskFromDatabase() {
        return Task.fromDatabase(1, null, "Old task", null, Priority.LOW,
                TODAY.minusDays(5), null, CREATED_AT, CREATED_AT);
    }

    @Test
    void createTask_withPastDueDate_throwsException() {
        assertThrows(IllegalArgumentException.class,
                () -> Task.createTask(null, "Buy bread", null, Priority.LOW, YESTERDAY));
    }

    @Test
    void createTask_withTodayDueDate_isAllowed() {
        Task task = Task.createTask(null, "Buy bread", null, Priority.LOW, TODAY);

        assertEquals(TODAY, task.getDueDate());
    }

    @Test
    void createTask_withoutDueDate_isAllowed() {
        Task task = Task.createTask(null, "Buy bread", null, Priority.LOW, null);

        assertNull(task.getDueDate());
    }

    @Test
    void fromDatabase_withPastDueDate_isAllowed() {
        assertDoesNotThrow(this::expiredTaskFromDatabase);
    }

    @Test
    void setDueDate_withSamePastDueDate_isAllowed() {
        Task task = expiredTaskFromDatabase();
        LocalDate sameDate = task.getDueDate();

        assertDoesNotThrow(() -> task.setDueDate(sameDate));
        assertEquals(sameDate, task.getDueDate());
    }

    @Test
    void setDueDate_withDifferentPastDueDate_throwsException() {
        Task task = expiredTaskFromDatabase();

        assertThrows(IllegalArgumentException.class, () -> task.setDueDate(YESTERDAY));
    }

    @Test
    void setDueDate_withFutureDueDate_isAllowed() {
        Task task = expiredTaskFromDatabase();
        LocalDate future = TODAY.plusDays(3);

        task.setDueDate(future);

        assertEquals(future, task.getDueDate());
    }
}
