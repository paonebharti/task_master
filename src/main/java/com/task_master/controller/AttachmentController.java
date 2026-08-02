package com.task_master.controller;

import com.task_master.dto.AttachmentDtos.*;
import com.task_master.entity.User;
import com.task_master.service.AttachmentService;
import com.task_master.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tasks/{taskId}/attachments")
@RequiredArgsConstructor
public class AttachmentController {

    private final AttachmentService attachmentService;
    private final UserService userService;

    @PostMapping
    public ResponseEntity<AttachmentResponse> add(@AuthenticationPrincipal UserDetails principal,
                                                    @PathVariable Long taskId,
                                                    @Valid @RequestBody CreateAttachmentRequest request) {
        User user = userService.getByEmail(principal.getUsername());
        return ResponseEntity.status(HttpStatus.CREATED).body(attachmentService.addAttachment(user, taskId, request));
    }

    @GetMapping
    public List<AttachmentResponse> list(@AuthenticationPrincipal UserDetails principal, @PathVariable Long taskId) {
        User user = userService.getByEmail(principal.getUsername());
        return attachmentService.listAttachments(user, taskId);
    }
}
