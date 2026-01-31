package com.example.task_manager.service;

import com.example.task_manager.dto.task.*;
import com.example.task_manager.exception.ResourceNotFoundException;
import com.example.task_manager.model.*;
import com.example.task_manager.repository.ActivityLogRepository;
import com.example.task_manager.repository.TaskRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class TaskService {

    private final TaskRepository taskRepository;
    private final TaskListService taskListService;
    private final UserService userService;
    private final WorkspaceService workspaceService;
    private final ActivityLogRepository activityLogRepository;
    private final NotificationService notificationService;
    private final EmailService emailService;

    @Transactional
    @CacheEvict(value = "tasks", allEntries = true)
    public TaskResponse createTask(CreateTaskRequest request, UUID userId) {
        log.info("Creating task: {}", request.getTitle());

        UUID taskListId = UUID.fromString(request.getTaskListId());
        TaskList taskList = taskListService.findById(taskListId);

        workspaceService.validateWorkspaceAccess(taskList.getBoard().getWorkspace().getId(), userId);

        User creator = userService.findById(userId);

        Task task = new Task();
        task.setTaskList(taskList);
        task.setTitle(request.getTitle());
        task.setDescription(request.getDescription());
        task.setStatus(request.getStatus() != null ? request.getStatus() : TaskStatus.TODO);
        task.setPriority(request.getPriority() != null ? request.getPriority() : Priority.MEDIUM);
        task.setDueDate(request.getDueDate());
        task.setCreatedBy(creator);

        if (request.getAssignedToId() != null) {
            User assignedUser = userService.findById(UUID.fromString(request.getAssignedToId()));
            task.setAssignedTo(assignedUser);
        }

        task = taskRepository.save(task);
        log.info("Task created with ID: {}", task.getId());

        // Create activity log
        createActivityLog(task, ActionType.CREATED, creator);

        // Send notification if assigned
        if (task.getAssignedTo() != null) {
            notifyTaskAssigned(task);
        }

        return mapToResponse(task);
    }

    @Transactional(readOnly = true)
    @Cacheable(value = "tasks", key = "#taskId")
    public TaskResponse getTaskById(UUID taskId, UUID userId) {
        log.info("Fetching task: {}", taskId);
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found"));

        workspaceService.validateWorkspaceAccess(task.getTaskList().getBoard().getWorkspace().getId(), userId);
        return mapToResponse(task);
    }

    @Transactional(readOnly = true)
    public Page<TaskResponse> getTasks(TaskFilterRequest filter, Pageable pageable, UUID userId) {
        log.info("Fetching tasks with filters");

        Specification<Task> spec = null;

        if (filter.getStatus() != null) {
            Specification<Task> statusSpec = (root, query, cb) -> cb.equal(root.get("status"), filter.getStatus());
            spec = spec == null ? statusSpec : spec.and(statusSpec);
        }

        if (filter.getPriority() != null) {
            Specification<Task> prioritySpec = (root, query, cb) -> cb.equal(root.get("priority"), filter.getPriority());
            spec = spec == null ? prioritySpec : spec.and(prioritySpec);
        }

        if (filter.getAssignedToId() != null) {
            UUID assignedToId = UUID.fromString(filter.getAssignedToId());
            Specification<Task> assignedSpec = (root, query, cb) -> cb.equal(root.get("assignedTo").get("id"), assignedToId);
            spec = spec == null ? assignedSpec : spec.and(assignedSpec);
        }

        if (filter.getDueDateFrom() != null) {
            Specification<Task> dueDateFromSpec = (root, query, cb) -> cb.greaterThanOrEqualTo(root.get("dueDate"), filter.getDueDateFrom());
            spec = spec == null ? dueDateFromSpec : spec.and(dueDateFromSpec);
        }

        if (filter.getDueDateTo() != null) {
            Specification<Task> dueDateToSpec = (root, query, cb) -> cb.lessThanOrEqualTo(root.get("dueDate"), filter.getDueDateTo());
            spec = spec == null ? dueDateToSpec : spec.and(dueDateToSpec);
        }

        if (filter.getBoardId() != null) {
            UUID boardId = UUID.fromString(filter.getBoardId());
            Specification<Task> boardSpec = (root, query, cb) -> cb.equal(root.get("taskList").get("board").get("id"), boardId);
            spec = spec == null ? boardSpec : spec.and(boardSpec);
        }

        Page<Task> tasks = taskRepository.findAll(spec, pageable);
        return tasks.map(this::mapToResponse);
    }

    @Transactional
    @CacheEvict(value = "tasks", allEntries = true)
    public TaskResponse updateTask(UUID taskId, UpdateTaskRequest request, UUID userId) {
        log.info("Updating task: {}", taskId);
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found"));

        workspaceService.validateWorkspaceAccess(task.getTaskList().getBoard().getWorkspace().getId(), userId);

        User updater = userService.findById(userId);
        boolean statusChanged = false;
        TaskStatus oldStatus = task.getStatus();

        if (request.getTitle() != null) {
            task.setTitle(request.getTitle());
        }
        if (request.getDescription() != null) {
            task.setDescription(request.getDescription());
        }
        if (request.getStatus() != null && request.getStatus() != task.getStatus()) {
            task.setStatus(request.getStatus());
            statusChanged = true;
        }
        if (request.getPriority() != null) {
            task.setPriority(request.getPriority());
        }
        if (request.getDueDate() != null) {
            task.setDueDate(request.getDueDate());
        }

        task = taskRepository.save(task);
        log.info("Task updated: {}", taskId);

        // Create activity log
        createActivityLog(task, ActionType.UPDATED, updater);

        // Send notification if task completed
        if (statusChanged && task.getStatus() == TaskStatus.DONE) {
            createActivityLog(task, ActionType.COMPLETED, updater);
            notifyTaskCompleted(task, updater);
        }

        return mapToResponse(task);
    }

    @Transactional
    @CacheEvict(value = "tasks", allEntries = true)
    public TaskResponse assignTask(UUID taskId, UUID assignedToId, UUID userId) {
        log.info("Assigning task {} to user {}", taskId, assignedToId);
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found"));

        workspaceService.validateWorkspaceAccess(task.getTaskList().getBoard().getWorkspace().getId(), userId);

        User assignedUser = userService.findById(assignedToId);
        User assigner = userService.findById(userId);

        task.setAssignedTo(assignedUser);
        task = taskRepository.save(task);

        // Create activity log
        createActivityLog(task, ActionType.ASSIGNED, assigner);

        // Send notification
        notifyTaskAssigned(task);

        log.info("Task assigned successfully");
        return mapToResponse(task);
    }

    @Transactional
    @CacheEvict(value = "tasks", allEntries = true)
    public void deleteTask(UUID taskId, UUID userId) {
        log.info("Deleting task: {}", taskId);
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found"));

        workspaceService.validateWorkspaceAccess(task.getTaskList().getBoard().getWorkspace().getId(), userId);

        taskRepository.delete(task);
        log.info("Task deleted: {}", taskId);
    }

    private void createActivityLog(Task task, ActionType action, User performedBy) {
        ActivityLog log = new ActivityLog();
        log.setTask(task);
        log.setAction(action);
        log.setPerformedBy(performedBy);
        activityLogRepository.save(log);
    }

    private void notifyTaskAssigned(Task task) {
        if (task.getAssignedTo() != null) {
            String message = String.format("You have been assigned to task: %s", task.getTitle());
            notificationService.createNotification(task.getAssignedTo(), message, NotificationType.EMAIL, true);

            // Send email
            emailService.sendTaskAssignedEmail(
                    task.getAssignedTo().getEmail(),
                    task.getTitle(),
                    task.getCreatedBy().getName()
            );
        }
    }

    private void notifyTaskCompleted(Task task, User completedBy) {
        String message = String.format("Task completed: %s by %s", task.getTitle(), completedBy.getName());

        // Notify creator if different from completer
        if (!task.getCreatedBy().getId().equals(completedBy.getId())) {
            notificationService.createNotification(task.getCreatedBy(), message, NotificationType.SYSTEM, false);
            emailService.sendTaskCompletedEmail(
                    task.getCreatedBy().getEmail(),
                    task.getTitle(),
                    completedBy.getName()
            );
        }
    }

    private TaskResponse mapToResponse(Task task) {
        return new TaskResponse(
                task.getId().toString(),
                task.getTaskList().getId().toString(),
                task.getTitle(),
                task.getDescription(),
                task.getStatus(),
                task.getPriority(),
                task.getDueDate(),
                task.getAssignedTo() != null ? task.getAssignedTo().getId().toString() : null,
                task.getAssignedTo() != null ? task.getAssignedTo().getName() : null,
                task.getCreatedBy().getId().toString(),
                task.getCreatedBy().getName(),
                task.getCreatedAt(),
                task.getUpdatedAt()
        );
    }
}
