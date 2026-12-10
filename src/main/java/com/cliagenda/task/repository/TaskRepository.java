package com.cliagenda.task.repository;

import com.cliagenda.task.model.Priority;
import com.cliagenda.task.model.Task;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface TaskRepository {
    Task save(Task task);

    Optional<Task> findById(int id);

    List<Task> findAll();

    List<Task> findByEventId(int idEvent);

    List<Task> findCompleted();

    List<Task> findPending();

    List<Task> findByTitle(String text);

    List<Task> findByPriority(Priority priority);

    List<Task> findByDueDateBetween(LocalDate from, LocalDate to);

    List<Task> findOverdue(LocalDate today);

    boolean update(Task task);

    boolean deleteById(int id);

    int deleteCompleted();
}
