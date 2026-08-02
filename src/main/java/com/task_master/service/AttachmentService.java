package com.taskmaster.service;

import com.taskmaster.dto.AttachmentDtos.*;
import com.taskmaster.entity.Attachment;
import com.taskmaster.entity.Task;
import com.taskmaster.entity.User;
import com.taskmaster.repository.AttachmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AttachmentService {

    private final AttachmentRepository attachmentRepository;
    private final TaskService taskService;

    public AttachmentResponse addAttachment(User uploader, Long taskId, CreateAttachmentRequest request) {
        Task task = taskService.findTask(taskId);
        taskService.requireAccess(task, uploader);

        Attachment attachment = Attachment.builder()
                .task(task)
                .uploadedBy(uploader)
                .filename(request.filename())
                .url(request.url())
                .build();

        attachment = attachmentRepository.save(attachment);
        return toResponse(attachment);
    }

    public List<AttachmentResponse> listAttachments(User requester, Long taskId) {
        Task task = taskService.findTask(taskId);
        taskService.requireAccess(task, requester);
        return attachmentRepository.findByTaskOrderByCreatedAtAsc(task).stream()
                .map(this::toResponse)
                .toList();
    }

    private AttachmentResponse toResponse(Attachment attachment) {
        return new AttachmentResponse(
                attachment.getId(),
                attachment.getTask().getId(),
                attachment.getUploadedBy().getId(),
                attachment.getFilename(),
                attachment.getUrl(),
                attachment.getCreatedAt()
        );
    }
}
