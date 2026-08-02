package com.taskmaster.controller;

import com.taskmaster.dto.CommentDtos.*;
import com.taskmaster.entity.User;
import com.taskmaster.service.CommentService;
import com.taskmaster.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tasks/{taskId}/comments")
@RequiredArgsConstructor
public class CommentController {

    private final CommentService commentService;
    private final UserService userService;

    @PostMapping
    public ResponseEntity<CommentResponse> add(@AuthenticationPrincipal UserDetails principal,
                                                @PathVariable Long taskId,
                                                @Valid @RequestBody CreateCommentRequest request) {
        User user = userService.getByEmail(principal.getUsername());
        return ResponseEntity.status(HttpStatus.CREATED).body(commentService.addComment(user, taskId, request));
    }

    @GetMapping
    public List<CommentResponse> list(@AuthenticationPrincipal UserDetails principal, @PathVariable Long taskId) {
        User user = userService.getByEmail(principal.getUsername());
        return commentService.listComments(user, taskId);
    }
}
