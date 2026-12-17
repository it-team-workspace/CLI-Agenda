package com.cliagenda.task.service;

import com.cliagenda.common.exception.DataAccessException;
import com.cliagenda.event.model.Event;
import com.cliagenda.event.model.EventType;
import com.cliagenda.event.model.Recurrence;
import com.cliagenda.event.repository.EventRepository;
import com.cliagenda.task.dto.CreateTaskDto;
import com.cliagenda.task.dto.TaskDto;
import com.cliagenda.task.dto.UpdateTaskDto;
import com.cliagenda.task.model.Priority;
import com.cliagenda.task.model.Task;
import com.cliagenda.task.repository.TaskRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class TaskServiceImplTest {

    private static final int EXISTING_ID = 1;
    private static final int NON_EXISTENT_ID = 99;
    private static final int EVENT_ID = 5;
    private static final LocalDate DUE_DATE = LocalDate.now().plusDays(7);
    private static final LocalDateTime CREATED_AT = LocalDateTime.of(2026, 12, 1, 10, 0);

    private TaskRepository taskRepository;
    private EventRepository eventRepository;
    private TaskService taskService;

    @BeforeEach
    void setUp() {
        taskRepository = mock(TaskRepository.class);
        eventRepository = mock(EventRepository.class);
        taskService = new TaskServiceImpl(taskRepository, eventRepository);
    }

    // helpers

    private static Task pendingTask(int id, String title) {
        return Task.fromDatabase(id, null, title, "Some description", Priority.LOW,
                DUE_DATE, null, CREATED_AT, CREATED_AT);
    }

    private static Task taskOfEvent(int id, int idEvent, String title) {
        return Task.fromDatabase(id, idEvent, title, null, Priority.LOW,
                DUE_DATE, null, CREATED_AT, CREATED_AT);
    }

    private static Event existingEvent(int id) {
        LocalDateTime startsAt = LocalDateTime.of(2026, 12, 20, 18, 0);

        return Event.createFromDatabase(id, "Birthday party", null, EventType.BIRTHDAY, startsAt, null, null,
                Recurrence.NONE, null, CREATED_AT, CREATED_AT);
    }

    private static Task completedTask(int id) {
        LocalDateTime completedAt = LocalDateTime.of(2026, 12, 2, 9, 30);

        return Task.fromDatabase(id, null, "Finished task", null, Priority.NONE,
                null, completedAt, CREATED_AT, CREATED_AT);
    }

    // create

    @Test
    void create_validDto_returnsSavedTask() {
        CreateTaskDto dto = new CreateTaskDto(null, "Buy bread", "Some description", Priority.LOW, DUE_DATE);
        when(taskRepository.save(any(Task.class))).thenReturn(pendingTask(EXISTING_ID, "Buy bread"));

        TaskDto result = taskService.create(dto);

        assertEquals(EXISTING_ID, result.id());
        assertEquals("Buy bread", result.title());
        assertEquals(Priority.LOW, result.priority());
        assertFalse(result.completed());
    }

    @Test
    void create_validDto_savesTaskInRepository() {
        CreateTaskDto dto = new CreateTaskDto(EVENT_ID, "Book venue", "Call before noon", Priority.HIGH, DUE_DATE);
        when(eventRepository.findById(EVENT_ID)).thenReturn(Optional.of(existingEvent(EVENT_ID)));
        when(taskRepository.save(any(Task.class))).thenReturn(pendingTask(EXISTING_ID, "Book venue"));

        taskService.create(dto);

        verify(eventRepository).findById(EVENT_ID);
        verify(taskRepository).save(any(Task.class));
    }

    @Test
    void create_withoutEvent_doesNotCheckEvents() {
        CreateTaskDto dto = new CreateTaskDto(null, "Buy bread", null, Priority.LOW, null);
        when(taskRepository.save(any(Task.class))).thenReturn(pendingTask(EXISTING_ID, "Buy bread"));

        taskService.create(dto);

        verifyNoInteractions(eventRepository);
    }

    @Test
    void create_nonExistentEvent_throwsNoSuchElementException() {
        CreateTaskDto dto = new CreateTaskDto(NON_EXISTENT_ID, "Book venue", null, Priority.HIGH, DUE_DATE);
        when(eventRepository.findById(NON_EXISTENT_ID)).thenReturn(Optional.empty());

        NoSuchElementException exception =
                assertThrows(NoSuchElementException.class, () -> taskService.create(dto));
        assertEquals("Event " + NON_EXISTENT_ID + " does not exist", exception.getMessage());

        verify(taskRepository, never()).save(any(Task.class));
    }

    @Test
    void create_repositoryFails_throwsDataAccessException() {
        CreateTaskDto dto = new CreateTaskDto(null, "Buy bread", null, Priority.LOW, null);
        when(taskRepository.save(any(Task.class)))
                .thenThrow(new DataAccessException("Error saving task", null));

        assertThrows(DataAccessException.class, () -> taskService.create(dto));
    }

    // findById

    @Test
    void findById_existingId_returnsTask() {
        when(taskRepository.findById(EXISTING_ID)).thenReturn(Optional.of(pendingTask(EXISTING_ID, "Buy bread")));

        TaskDto result = taskService.findById(EXISTING_ID);

        assertEquals(EXISTING_ID, result.id());
        assertEquals("Buy bread", result.title());
    }

    @Test
    void findById_nonExistentId_throwsNoSuchElementException() {
        when(taskRepository.findById(NON_EXISTENT_ID)).thenReturn(Optional.empty());

        NoSuchElementException exception =
                assertThrows(NoSuchElementException.class, () -> taskService.findById(NON_EXISTENT_ID));

        assertEquals("Task 99 does not exist", exception.getMessage());
    }

    // findAll

    @Test
    void findAll_tasksExist_returnsAllTasks() {
        when(taskRepository.findAll()).thenReturn(List.of(
                pendingTask(1, "Buy bread"),
                pendingTask(2, "Call the bank")));

        List<TaskDto> result = taskService.findAll();

        assertEquals(2, result.size());
        assertEquals("Buy bread", result.get(0).title());
        assertEquals("Call the bank", result.get(1).title());
    }

    @Test
    void findAll_noTasks_returnsEmptyList() {
        when(taskRepository.findAll()).thenReturn(List.of());

        List<TaskDto> result = taskService.findAll();

        assertTrue(result.isEmpty());
    }

    // findCompleted

    @Test
    void findCompleted_completedTasksExist_returnsCompletedTasks() {
        when(taskRepository.findCompleted()).thenReturn(List.of(completedTask(1), completedTask(2)));

        List<TaskDto> result = taskService.findCompleted();

        assertEquals(2, result.size());
        assertTrue(result.get(0).completed());
        assertTrue(result.get(1).completed());
        assertEquals(1, result.get(0).id());
        assertEquals(2, result.get(1).id());
    }

    @Test
    void findCompleted_noCompletedTasks_returnsEmptyList() {
        when(taskRepository.findCompleted()).thenReturn(List.of());

        List<TaskDto> result = taskService.findCompleted();

        assertTrue(result.isEmpty());
    }

    // findPending

    @Test
    void findPending_pendingTasksExist_returnsPendingTasks() {
        when(taskRepository.findPending()).thenReturn(List.of(
                pendingTask(1, "Buy bread"),
                pendingTask(2, "Call the bank")));

        List<TaskDto> result = taskService.findPending();

        assertEquals(2, result.size());
        assertFalse(result.get(0).completed());
        assertFalse(result.get(1).completed());
        assertEquals("Buy bread", result.get(0).title());
        assertEquals("Call the bank", result.get(1).title());
    }

    @Test
    void findPending_noPendingTasks_returnsEmptyList() {
        when(taskRepository.findPending()).thenReturn(List.of());

        List<TaskDto> result = taskService.findPending();

        assertTrue(result.isEmpty());
    }

    // findByTitle

    @Test
    void findByTitle_matchingTasks_returnsMatches() {
        when(taskRepository.findByTitle("bread")).thenReturn(List.of(
                pendingTask(1, "Buy bread"),
                pendingTask(2, "Bread for dinner")));

        List<TaskDto> result = taskService.findByTitle("bread");

        assertEquals(2, result.size());
        assertEquals("Buy bread", result.get(0).title());
        assertEquals("Bread for dinner", result.get(1).title());
    }

    @Test
    void findByTitle_noMatches_returnsEmptyList() {
        when(taskRepository.findByTitle("dentist")).thenReturn(List.of());

        List<TaskDto> result = taskService.findByTitle("dentist");

        assertTrue(result.isEmpty());
    }

    @Test
    void findByTitle_nullText_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> taskService.findByTitle(null));

        verifyNoInteractions(taskRepository);
    }

    @Test
    void findByTitle_blankText_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> taskService.findByTitle("   "));

        verifyNoInteractions(taskRepository);
    }

    @Test
    void findByTitle_textWithSurroundingSpaces_searchesStrippedText() {
        when(taskRepository.findByTitle("bread")).thenReturn(List.of());

        taskService.findByTitle("  bread  ");

        verify(taskRepository).findByTitle("bread");
    }

    // findByPriority

    @Test
    void findByPriority_tasksWithThatPriority_returnsThem() {
        when(taskRepository.findByPriority(Priority.LOW)).thenReturn(List.of(
                pendingTask(1, "Buy bread"),
                pendingTask(2, "Call the bank")));

        List<TaskDto> result = taskService.findByPriority(Priority.LOW);

        assertEquals(2, result.size());
        assertEquals(Priority.LOW, result.get(0).priority());
        assertEquals(Priority.LOW, result.get(1).priority());
        verify(taskRepository).findByPriority(Priority.LOW);
    }

    @Test
    void findByPriority_noTasksWithThatPriority_returnsEmptyList() {
        when(taskRepository.findByPriority(Priority.HIGH)).thenReturn(List.of());

        List<TaskDto> result = taskService.findByPriority(Priority.HIGH);

        assertTrue(result.isEmpty());
    }

    @Test
    void findByPriority_nullPriority_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> taskService.findByPriority(null));

        verifyNoInteractions(taskRepository);
    }

    // findByDueDateBetween

    @Test
    void findByDueDateBetween_tasksInRange_returnsThem() {
        LocalDate from = DUE_DATE.minusDays(1);
        LocalDate to = DUE_DATE.plusDays(1);
        when(taskRepository.findByDueDateBetween(from, to)).thenReturn(List.of(
                pendingTask(1, "Buy bread"),
                pendingTask(2, "Call the bank")));

        List<TaskDto> result = taskService.findByDueDateBetween(from, to);

        assertEquals(2, result.size());
        assertEquals(DUE_DATE, result.get(0).dueDate());
        verify(taskRepository).findByDueDateBetween(from, to);
    }

    @Test
    void findByDueDateBetween_noTasksInRange_returnsEmptyList() {
        LocalDate from = DUE_DATE.plusDays(10);
        LocalDate to = DUE_DATE.plusDays(20);
        when(taskRepository.findByDueDateBetween(from, to)).thenReturn(List.of());

        List<TaskDto> result = taskService.findByDueDateBetween(from, to);

        assertTrue(result.isEmpty());
    }

    @Test
    void findByDueDateBetween_sameDay_isAllowed() {
        when(taskRepository.findByDueDateBetween(DUE_DATE, DUE_DATE))
                .thenReturn(List.of(pendingTask(1, "Buy bread")));

        List<TaskDto> result = taskService.findByDueDateBetween(DUE_DATE, DUE_DATE);

        assertEquals(1, result.size());
    }

    @Test
    void findByDueDateBetween_nullFrom_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class,
                () -> taskService.findByDueDateBetween(null, DUE_DATE));

        verifyNoInteractions(taskRepository);
    }

    @Test
    void findByDueDateBetween_nullTo_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class,
                () -> taskService.findByDueDateBetween(DUE_DATE, null));

        verifyNoInteractions(taskRepository);
    }

    @Test
    void findByDueDateBetween_fromAfterTo_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class,
                () -> taskService.findByDueDateBetween(DUE_DATE.plusDays(1), DUE_DATE));

        verifyNoInteractions(taskRepository);
    }

    // findOverdue

    @Test
    void findOverdue_overdueTasksExist_returnsThem() {
        LocalDate pastDate = LocalDate.now().minusDays(3);
        Task overdue = Task.fromDatabase(1, null, "Pay the bill", null, Priority.HIGH,
                pastDate, null, CREATED_AT, CREATED_AT);
        when(taskRepository.findOverdue(any(LocalDate.class))).thenReturn(List.of(overdue));

        List<TaskDto> result = taskService.findOverdue();

        assertEquals(1, result.size());
        assertEquals("Pay the bill", result.get(0).title());
        assertEquals(pastDate, result.get(0).dueDate());
        assertFalse(result.get(0).completed());
    }

    @Test
    void findOverdue_noOverdueTasks_returnsEmptyList() {
        when(taskRepository.findOverdue(any(LocalDate.class))).thenReturn(List.of());

        List<TaskDto> result = taskService.findOverdue();

        assertTrue(result.isEmpty());
    }

    @Test
    void findOverdue_passesTodayToRepository() {
        when(taskRepository.findOverdue(any(LocalDate.class))).thenReturn(List.of());

        taskService.findOverdue();

        verify(taskRepository).findOverdue(LocalDate.now());
    }

    // findByEventId

    @Test
    void findByEventId_eventWithTasks_returnsTasksOfThatEvent() {
        when(taskRepository.findByEventId(EVENT_ID)).thenReturn(List.of(
                taskOfEvent(1, EVENT_ID, "Send invitations"),
                taskOfEvent(2, EVENT_ID, "Order the cake")));

        List<TaskDto> result = taskService.findByEventId(EVENT_ID);

        assertEquals(2, result.size());
        assertEquals(EVENT_ID, result.get(0).idEvent());
        assertEquals(EVENT_ID, result.get(1).idEvent());
    }

    @Test
    void findByEventId_eventWithoutTasks_returnsEmptyList() {
        when(taskRepository.findByEventId(EVENT_ID)).thenReturn(List.of());

        List<TaskDto> result = taskService.findByEventId(EVENT_ID);

        assertTrue(result.isEmpty());
    }

    // update

    @Test
    void update_nullId_throwsIllegalArgumentException() {
        UpdateTaskDto dto = new UpdateTaskDto(null, null, "New title", null, Priority.HIGH, null);

        IllegalArgumentException exception =
                assertThrows(IllegalArgumentException.class, () -> taskService.update(dto));
        assertEquals("Task id is required to update", exception.getMessage());

        verifyNoInteractions(taskRepository);
    }

    @Test
    void update_nonExistentId_throwsNoSuchElementException() {
        UpdateTaskDto dto = new UpdateTaskDto(NON_EXISTENT_ID, null, "New title", null, Priority.HIGH, null);
        when(taskRepository.findById(NON_EXISTENT_ID)).thenReturn(Optional.empty());

        assertThrows(NoSuchElementException.class, () -> taskService.update(dto));

        verify(taskRepository, never()).update(any(Task.class));
    }

    @Test
    void update_existingTask_returnsTaskWithNewData() {
        Task task = pendingTask(EXISTING_ID, "Old title");
        UpdateTaskDto dto = new UpdateTaskDto(EXISTING_ID, EVENT_ID, "New title", "New description", Priority.HIGH, DUE_DATE);
        when(eventRepository.findById(EVENT_ID)).thenReturn(Optional.of(existingEvent(EVENT_ID)));
        when(taskRepository.findById(EXISTING_ID)).thenReturn(Optional.of(task));
        when(taskRepository.update(task)).thenReturn(true);

        TaskDto result = taskService.update(dto);

        verify(taskRepository).update(task);
        assertEquals("New title", result.title());
    }

    @Test
    void update_nonExistentEvent_throwsNoSuchElementException() {
        Task task = pendingTask(EXISTING_ID, "Old title");
        UpdateTaskDto dto = new UpdateTaskDto(EXISTING_ID, NON_EXISTENT_ID, "New title", null, Priority.LOW, null);
        when(taskRepository.findById(EXISTING_ID)).thenReturn(Optional.of(task));
        when(eventRepository.findById(NON_EXISTENT_ID)).thenReturn(Optional.empty());

        NoSuchElementException exception =
                assertThrows(NoSuchElementException.class, () -> taskService.update(dto));
        assertEquals("Event " + NON_EXISTENT_ID + " does not exist", exception.getMessage());

        verify(taskRepository, never()).update(any(Task.class));
    }

    @Test
    void update_nonExistentTask_doesNotCheckEvents() {
        UpdateTaskDto dto = new UpdateTaskDto(NON_EXISTENT_ID, EVENT_ID, "New title", null, Priority.LOW, null);
        when(taskRepository.findById(NON_EXISTENT_ID)).thenReturn(Optional.empty());

        assertThrows(NoSuchElementException.class, () -> taskService.update(dto));

        verifyNoInteractions(eventRepository);
    }

    @Test
    void update_repositoryUpdatesNoRow_throwsNoSuchElementException() {
        Task task = pendingTask(EXISTING_ID, "Old title");
        UpdateTaskDto dto = new UpdateTaskDto(EXISTING_ID, null, "New title", null, Priority.LOW, null);

        when(taskRepository.findById(EXISTING_ID)).thenReturn(Optional.of(task));
        when(taskRepository.update(task)).thenReturn(false);

        assertThrows(NoSuchElementException.class, () -> taskService.update(dto));
    }

    // markAsCompleted

    @Test
    void markAsCompleted_pendingTask_returnsCompletedTask() {
        Task task = pendingTask(EXISTING_ID, "Buy bread");
        when(taskRepository.findById(EXISTING_ID)).thenReturn(Optional.of(task));
        when(taskRepository.update(task)).thenReturn(true);

        TaskDto result = taskService.markAsCompleted(EXISTING_ID);
        assertTrue(result.completed());
        assertNotNull(result.completedAt());

        verify(taskRepository).update(task);
    }

    @Test
    void markAsCompleted_nonExistentId_throwsNoSuchElementException() {
        when(taskRepository.findById(NON_EXISTENT_ID)).thenReturn(Optional.empty());

        assertThrows(NoSuchElementException.class, () -> taskService.markAsCompleted(NON_EXISTENT_ID));

        verify(taskRepository, never()).update(any(Task.class));
    }

    // markAsPending

    @Test
    void markAsPending_completedTask_returnsPendingTask() {
        Task task = completedTask(EXISTING_ID);
        when(taskRepository.findById(EXISTING_ID)).thenReturn(Optional.of(task));
        when(taskRepository.update(task)).thenReturn(true);

        TaskDto result = taskService.markAsPending(EXISTING_ID);
        assertFalse(result.completed());
        assertNull(result.completedAt());

        verify(taskRepository).update(task);
    }

    @Test
    void markAsPending_nonExistentId_throwsNoSuchElementException() {
        when(taskRepository.findById(NON_EXISTENT_ID)).thenReturn(Optional.empty());

        assertThrows(NoSuchElementException.class, () -> taskService.markAsPending(NON_EXISTENT_ID));

        verify(taskRepository, never()).update(any(Task.class));
    }

    // delete

    @Test
    void delete_existingId_callsRepositoryDelete() {
        when(taskRepository.deleteById(EXISTING_ID)).thenReturn(true);

        taskService.delete(EXISTING_ID);

        verify(taskRepository).deleteById(EXISTING_ID);
    }

    @Test
    void delete_nonExistentId_throwsNoSuchElementException() {
        when(taskRepository.deleteById(NON_EXISTENT_ID)).thenReturn(false);

        NoSuchElementException exception =
                assertThrows(NoSuchElementException.class, () -> taskService.delete(NON_EXISTENT_ID));

        assertEquals("Task 99 does not exist", exception.getMessage());
    }

    // deleteCompleted

    @Test
    void deleteCompleted_returnsNumberOfDeletedTasks() {
        when(taskRepository.deleteCompleted()).thenReturn(3);

        assertEquals(3, taskService.deleteCompleted());
        verify(taskRepository).deleteCompleted();
    }

    @Test
    void deleteCompleted_noCompletedTasks_returnsZero() {
        when(taskRepository.deleteCompleted()).thenReturn(0);

        assertEquals(0, taskService.deleteCompleted());
    }

    @Test
    void deleteCompleted_repositoryFails_throwsDataAccessException() {
        when(taskRepository.deleteCompleted())
                .thenThrow(new DataAccessException("Error deleting completed tasks", null));

        assertThrows(DataAccessException.class, () -> taskService.deleteCompleted());
    }
}
