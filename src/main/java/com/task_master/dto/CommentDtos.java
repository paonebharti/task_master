package com.task_master.dto;

import jakarta.validation.constraints.NotBlank;

import java.time.Instant;

public class CommentDtos {

    public record CreateCommentRequest(@NotBlank String content) {}

    public record CommentResponse(
            Long id,
            Long taskId,
            Long authorId,
            String authorName,
            String content,
            Instant createdAt
    ) {}
}
