package com.task_master.service;

import com.task_master.dto.CommentDtos.*;
import com.task_master.entity.Comment;
import com.task_master.entity.Task;
import com.task_master.entity.User;
import com.task_master.repository.CommentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CommentService {

    private final CommentRepository commentRepository;
    private final TaskService taskService;

    public CommentResponse addComment(User author, Long taskId, CreateCommentRequest request) {
        Task task = taskService.findTask(taskId);
        taskService.requireAccess(task, author);

        Comment comment = Comment.builder().task(task).author(author).content(request.content()).build();
        comment = commentRepository.save(comment);
        return toResponse(comment);
    }

    public List<CommentResponse> listComments(User requester, Long taskId) {
        Task task = taskService.findTask(taskId);
        taskService.requireAccess(task, requester);
        return commentRepository.findByTaskOrderByCreatedAtAsc(task).stream()
                .map(this::toResponse)
                .toList();
    }

    private CommentResponse toResponse(Comment comment) {
        return new CommentResponse(
                comment.getId(),
                comment.getTask().getId(),
                comment.getAuthor().getId(),
                comment.getAuthor().getName(),
                comment.getContent(),
                comment.getCreatedAt()
        );
    }
}
