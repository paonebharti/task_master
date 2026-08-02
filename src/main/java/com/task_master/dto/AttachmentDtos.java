package com.task_master.dto;

import jakarta.validation.constraints.NotBlank;

import java.time.Instant;

public class AttachmentDtos {

    public record CreateAttachmentRequest(
            @NotBlank String filename,
            @NotBlank String url
    ) {}

    public record AttachmentResponse(
            Long id,
            Long taskId,
            Long uploadedById,
            String filename,
            String url,
            Instant createdAt
    ) {}
}
