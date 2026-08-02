package com.task_master.dto;

import com.task_master.entity.TaskStatus;
import jakarta.validation.constraints.NotBlank;

import java.time.Instant;
import java.time.LocalDate;

public class TaskDtos {

    public record CreateTaskRequest(
            @NotBlank String title,
            String description,
            LocalDate dueDate,
            Long teamId,
            Long assigneeId
    ) {}

    public record UpdateTaskRequest(
            String title,
            String description,
            LocalDate dueDate,
            TaskStatus status,
            Long assigneeId
    ) {}

    public record AssignTaskRequest(Long assigneeId) {}

    public record TaskResponse(
            Long id,
            String title,
            String description,
            LocalDate dueDate,
            TaskStatus status,
            Long creatorId,
            Long assigneeId,
            String assigneeName,
            Long teamId,
            Instant createdAt,
            Instant updatedAt
    ) {}
}
