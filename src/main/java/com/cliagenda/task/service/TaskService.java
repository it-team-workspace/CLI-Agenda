package com.cliagenda.task.service;

import com.cliagenda.task.dto.CreateTaskDto;
import com.cliagenda.task.dto.TaskDto;
import com.cliagenda.task.dto.UpdateTaskDto;
import com.cliagenda.task.model.Priority;

import java.time.LocalDate;
import java.util.List;

public interface TaskService {
    TaskDto create(CreateTaskDto dto);

    TaskDto findById(int id);

    List<TaskDto> findAll();

    List<TaskDto> findByEventId(int idEvent);

    List<TaskDto> findCompleted();

    List<TaskDto> findPending();

    List<TaskDto> findByTitle(String text);

    List<TaskDto> findByPriority(Priority priority);

    List<TaskDto> findByDueDateBetween(LocalDate from, LocalDate to);

    List<TaskDto> findOverdue();

    TaskDto update(UpdateTaskDto dto);

    TaskDto markAsCompleted(int id);

    TaskDto markAsPending(int id);

    void delete(int id);

    int deleteCompleted();
}
