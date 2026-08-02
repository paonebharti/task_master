package com.task_master.service;

import com.task_master.dto.TaskDtos.*;
import com.task_master.entity.*;
import com.task_master.exception.AccessDeniedCustomException;
import com.task_master.exception.ResourceNotFoundException;
import com.task_master.repository.TaskRepository;
import com.task_master.repository.UserRepository;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TaskService {

    private final TaskRepository taskRepository;
    private final UserRepository userRepository;
    private final TeamService teamService;

    public TaskResponse createTask(User creator, CreateTaskRequest request) {
        Task.TaskBuilder builder = Task.builder()
                .title(request.title())
                .description(request.description())
                .dueDate(request.dueDate())
                .creator(creator);

        if (request.teamId() != null) {
            Team team = teamService.findTeam(request.teamId());
            teamService.requireMember(team, creator);
            builder.team(team);
        }

        if (request.assigneeId() != null) {
            builder.assignee(findUser(request.assigneeId()));
        }

        Task task = taskRepository.save(builder.build());
        return toResponse(task);
    }

    public List<TaskResponse> listTasks(User requester, TaskStatus status, Long teamId, String search, String sortBy, String direction) {
        Specification<Task> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            // Visible tasks: created by me, assigned to me, or belonging to a team I'm on.
            predicates.add(cb.or(
                    cb.equal(root.get("creator"), requester),
                    cb.equal(root.get("assignee"), requester)
            ));

            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            if (teamId != null) {
                predicates.add(cb.equal(root.get("team").get("id"), teamId));
            }
            if (search != null && !search.isBlank()) {
                String like = "%" + search.toLowerCase() + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("title")), like),
                        cb.like(cb.lower(root.get("description")), like)
                ));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };

        Sort.Direction dir = "desc".equalsIgnoreCase(direction) ? Sort.Direction.DESC : Sort.Direction.ASC;
        String sortField = List.of("dueDate", "createdAt", "title", "status").contains(sortBy) ? sortBy : "createdAt";

        return taskRepository.findAll(spec, Sort.by(dir, sortField)).stream()
                .map(this::toResponse)
                .toList();
    }

    public TaskResponse getTask(User requester, Long taskId) {
        Task task = findTask(taskId);
        requireAccess(task, requester);
        return toResponse(task);
    }

    public TaskResponse updateTask(User requester, Long taskId, UpdateTaskRequest request) {
        Task task = findTask(taskId);
        requireAccess(task, requester);

        if (request.title() != null) task.setTitle(request.title());
        if (request.description() != null) task.setDescription(request.description());
        if (request.dueDate() != null) task.setDueDate(request.dueDate());
        if (request.status() != null) task.setStatus(request.status());
        if (request.assigneeId() != null) task.setAssignee(findUser(request.assigneeId()));

        task = taskRepository.save(task);
        return toResponse(task);
    }

    public TaskResponse assignTask(User requester, Long taskId, AssignTaskRequest request) {
        Task task = findTask(taskId);
        requireAccess(task, requester);
        task.setAssignee(findUser(request.assigneeId()));
        task = taskRepository.save(task);
        return toResponse(task);
    }

    public TaskResponse markCompleted(User requester, Long taskId) {
        Task task = findTask(taskId);
        requireAccess(task, requester);
        task.setStatus(TaskStatus.COMPLETED);
        task = taskRepository.save(task);
        return toResponse(task);
    }

    public void deleteTask(User requester, Long taskId) {
        Task task = findTask(taskId);
        if (!task.getCreator().getId().equals(requester.getId())) {
            throw new AccessDeniedCustomException("Only the task creator can delete this task");
        }
        taskRepository.delete(task);
    }

    public Task findTask(Long taskId) {
        return taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found"));
    }

    public void requireAccess(Task task, User user) {
        boolean isCreator = task.getCreator().getId().equals(user.getId());
        boolean isAssignee = task.getAssignee() != null && task.getAssignee().getId().equals(user.getId());
        boolean isTeamMember = false;
        if (task.getTeam() != null) {
            try {
                teamService.requireMember(task.getTeam(), user);
                isTeamMember = true;
            } catch (AccessDeniedCustomException ignored) {
                isTeamMember = false;
            }
        }
        if (!isCreator && !isAssignee && !isTeamMember) {
            throw new AccessDeniedCustomException("You do not have access to this task");
        }
    }

    private User findUser(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    private TaskResponse toResponse(Task task) {
        return new TaskResponse(
                task.getId(),
                task.getTitle(),
                task.getDescription(),
                task.getDueDate(),
                task.getStatus(),
                task.getCreator().getId(),
                task.getAssignee() != null ? task.getAssignee().getId() : null,
                task.getAssignee() != null ? task.getAssignee().getName() : null,
                task.getTeam() != null ? task.getTeam().getId() : null,
                task.getCreatedAt(),
                task.getUpdatedAt()
        );
    }
}
