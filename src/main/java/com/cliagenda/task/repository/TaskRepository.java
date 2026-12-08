package com.cliagenda.task.repository;

import com.cliagenda.task.model.Task;

import java.util.List;
import java.util.Optional;

public interface TaskRepository {
    Task save(Task task);

    Optional<Task> findById(int id);

    List<Task> findAll();

    List<Task> findByEventId(int idEvent);

    boolean update(Task task);

    boolean deleteById(int id);
}
