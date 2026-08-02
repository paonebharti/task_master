package com.task_master.service;

import com.task_master.dto.AttachmentDtos.*;
import com.task_master.entity.Attachment;
import com.task_master.entity.Task;
import com.task_master.entity.User;
import com.task_master.repository.AttachmentRepository;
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
