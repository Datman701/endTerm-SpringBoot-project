package com.example.task_manager.service;

import com.example.task_manager.dto.analytics.OverdueTasksDTO;
import com.example.task_manager.dto.analytics.UserTaskCompletionDTO;
import com.example.task_manager.model.Task;
import com.example.task_manager.model.Workspace;
import com.example.task_manager.repository.TaskRepository;
import com.example.task_manager.repository.WorkspaceRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class AnalyticsService {

    private final TaskRepository taskRepository;
    private final WorkspaceRepository workspaceRepository;
    private final WorkspaceService workspaceService;
    private final UserService userService;

    @Transactional(readOnly = true)
    public UserTaskCompletionDTO getUserCompletionRate(UUID userId, UUID requesterId) {
        log.info("Calculating completion rate for user: {}", userId);

        // Ensure user exists
        var user = userService.findById(userId);

        // Get completed tasks
        List<Task> completedTasks = taskRepository.findCompletedTasksByUserId(userId);
        Long completedCount = (long) completedTasks.size();

        // Get total tasks
        Long totalCount = taskRepository.countTasksByUserId(userId);

        // Calculate completion rate
        Double completionRate = totalCount > 0 ? (completedCount * 100.0) / totalCount : 0.0;

        log.info("User {} completion rate: {}%", userId, completionRate);

        return new UserTaskCompletionDTO(
                userId.toString(),
                user.getName(),
                totalCount,
                completedCount,
                Math.round(completionRate * 100.0) / 100.0
        );
    }

    @Transactional(readOnly = true)
    public OverdueTasksDTO getOverdueTasksByWorkspace(UUID workspaceId, UUID userId) {
        log.info("Fetching overdue tasks for workspace: {}", workspaceId);

        // Validate workspace access
        workspaceService.validateWorkspaceAccess(workspaceId, userId);

        Workspace workspace = workspaceRepository.findById(workspaceId)
                .orElseThrow(() -> new com.example.task_manager.exception.ResourceNotFoundException("Workspace not found"));

        // Get overdue tasks
        LocalDate today = LocalDate.now();
        List<Task> overdueTasks = taskRepository.findOverdueTasksByWorkspaceId(workspaceId, today);
        Long overdueCount = (long) overdueTasks.size();

        log.info("Workspace {} has {} overdue tasks", workspaceId, overdueCount);

        return new OverdueTasksDTO(
                workspaceId.toString(),
                workspace.getName(),
                overdueCount
        );
    }
}
