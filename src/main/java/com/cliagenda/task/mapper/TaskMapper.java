package com.cliagenda.task.mapper;

import com.cliagenda.task.dto.CreateTaskDto;
import com.cliagenda.task.dto.TaskDto;
import com.cliagenda.task.dto.UpdateTaskDto;
import com.cliagenda.task.model.Task;

import java.util.List;

public final class TaskMapper {
    private TaskMapper() { }

    public static Task toEntity(CreateTaskDto dto) {
        return Task.createTask(dto.idEvent(), dto.title(), dto.description(), dto.priority(), dto.dueDate());
    }

    public static void updateEntity(Task task, UpdateTaskDto dto) {
        task.setIdEvent(dto.idEvent());
        task.setTitle(dto.title());
        task.setDescription(dto.description());
        task.setPriority(dto.priority());
        task.setDueDate(dto.dueDate());
    }

    public static TaskDto toDto(Task task) {
        return new TaskDto(task.getId(), task.getIdEvent(), task.getTitle(), task.getDescription(),
                task.getPriority(), task.getDueDate(), task.getCompletedAt(), task.isCompleted(),
                task.getCreatedAt(), task.getUpdatedAt());
    }

    public static List<TaskDto> toDtoList(List<Task> tasks) {
        return tasks.stream().map(TaskMapper::toDto).toList();
    }
}
