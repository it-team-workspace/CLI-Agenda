package com.cliagenda.task.service;

import com.cliagenda.task.dto.CreateTaskDto;
import com.cliagenda.task.dto.TaskDto;
import com.cliagenda.task.dto.UpdateTaskDto;
import com.cliagenda.task.mapper.TaskMapper;
import com.cliagenda.task.model.Priority;
import com.cliagenda.task.model.Task;
import com.cliagenda.task.repository.TaskRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.NoSuchElementException;

public class TaskService {
    private final TaskRepository taskRepository;

    public TaskService(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    public TaskDto create(CreateTaskDto dto) {
        // TODO: where an EventRepository exists, check that the event dto.idEvent() exists.
        Task saved = taskRepository.save(TaskMapper.toEntity(dto));

        return TaskMapper.toDto(saved);
    }

    public TaskDto findById(int id) {
        return TaskMapper.toDto(getTaskOrThrow(id));
    }

    public List<TaskDto> findAll() {
        return TaskMapper.toDtoList(taskRepository.findAll());
    }

    public List<TaskDto> findByEventId(int idEvent) {
        return TaskMapper.toDtoList(taskRepository.findByEventId(idEvent));
    }

    public List<TaskDto> findCompleted() {
        return TaskMapper.toDtoList(taskRepository.findCompleted());
    }

    public List<TaskDto> findPending() {
        return TaskMapper.toDtoList(taskRepository.findPending());
    }

    public List<TaskDto> findByTitle(String text) {
        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException("Search text cannot be empty");
        }

        return TaskMapper.toDtoList(taskRepository.findByTitle(text.strip()));
    }

    public List<TaskDto> findByPriority(Priority priority) {
        if (priority == null) {
            throw new IllegalArgumentException("Priority is required");
        }

        return TaskMapper.toDtoList(taskRepository.findByPriority(priority));
    }

    public List<TaskDto> findByDueDateBetween(LocalDate from, LocalDate to) {
        if (from == null || to == null) {
            throw new IllegalArgumentException("Both dates are required");
        }
        if (from.isAfter(to)) {
            throw new IllegalArgumentException("Start date cannot be after end date");
        }

        return TaskMapper.toDtoList(taskRepository.findByDueDateBetween(from, to));
    }

    public List<TaskDto> findOverdue() {
        return TaskMapper.toDtoList(taskRepository.findOverdue(LocalDate.now()));
    }

    public TaskDto update(UpdateTaskDto dto) {
        if (dto.id() == null) {
            throw new IllegalArgumentException("Task id is required to update");
        }
        // TODO: where an EventRepository exists, check that the event dto.idEvent() exists.
        Task task = getTaskOrThrow(dto.id());
        TaskMapper.updateEntity(task, dto);

        return persist(task);
    }

    public TaskDto markAsCompleted(int id) {
        Task task = getTaskOrThrow(id);
        task.markAsCompleted();

        return persist(task);
    }

    public TaskDto markAsPending(int id) {
        Task task = getTaskOrThrow(id);
        task.markAsPending();

        return persist(task);
    }

    public void delete(int id) {
        if (!taskRepository.deleteById(id)) {
            throw new NoSuchElementException("Task " + id + " does not exist");
        }
    }

    public int deleteCompleted() {
        return taskRepository.deleteCompleted();
    }

    private Task getTaskOrThrow(int id) {
        return taskRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Task " + id + " does not exist"));
    }

    private TaskDto persist(Task task) {
        if (!taskRepository.update(task)) {
            throw new NoSuchElementException("Task " + task.getId() + " does not exist");
        }

        return TaskMapper.toDto(getTaskOrThrow(task.getId()));
    }
}
