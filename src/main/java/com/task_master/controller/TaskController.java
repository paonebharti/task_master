package com.task_master.controller;

import com.task_master.dto.TaskDtos.*;
import com.task_master.entity.TaskStatus;
import com.task_master.entity.User;
import com.task_master.service.TaskService;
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
@RequestMapping("/api/tasks")
@RequiredArgsConstructor
public class TaskController {

    private final TaskService taskService;
    private final UserService userService;

    @PostMapping
    public ResponseEntity<TaskResponse> create(@AuthenticationPrincipal UserDetails principal,
                                                @Valid @RequestBody CreateTaskRequest request) {
        User user = userService.getByEmail(principal.getUsername());
        return ResponseEntity.status(HttpStatus.CREATED).body(taskService.createTask(user, request));
    }

    @GetMapping
    public List<TaskResponse> list(@AuthenticationPrincipal UserDetails principal,
                                    @RequestParam(required = false) TaskStatus status,
                                    @RequestParam(required = false) Long teamId,
                                    @RequestParam(required = false) String search,
                                    @RequestParam(defaultValue = "createdAt") String sortBy,
                                    @RequestParam(defaultValue = "desc") String direction) {
        User user = userService.getByEmail(principal.getUsername());
        return taskService.listTasks(user, status, teamId, search, sortBy, direction);
    }

    @GetMapping("/{taskId}")
    public TaskResponse get(@AuthenticationPrincipal UserDetails principal, @PathVariable Long taskId) {
        User user = userService.getByEmail(principal.getUsername());
        return taskService.getTask(user, taskId);
    }

    @PutMapping("/{taskId}")
    public TaskResponse update(@AuthenticationPrincipal UserDetails principal,
                                @PathVariable Long taskId,
                                @RequestBody UpdateTaskRequest request) {
        User user = userService.getByEmail(principal.getUsername());
        return taskService.updateTask(user, taskId, request);
    }

    @PatchMapping("/{taskId}/complete")
    public TaskResponse complete(@AuthenticationPrincipal UserDetails principal, @PathVariable Long taskId) {
        User user = userService.getByEmail(principal.getUsername());
        return taskService.markCompleted(user, taskId);
    }

    @PostMapping("/{taskId}/assign")
    public TaskResponse assign(@AuthenticationPrincipal UserDetails principal,
                                @PathVariable Long taskId,
                                @Valid @RequestBody AssignTaskRequest request) {
        User user = userService.getByEmail(principal.getUsername());
        return taskService.assignTask(user, taskId, request);
    }

    @DeleteMapping("/{taskId}")
    public ResponseEntity<Void> delete(@AuthenticationPrincipal UserDetails principal, @PathVariable Long taskId) {
        User user = userService.getByEmail(principal.getUsername());
        taskService.deleteTask(user, taskId);
        return ResponseEntity.noContent().build();
    }
}
