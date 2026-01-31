package com.example.task_manager.controller;

import com.example.task_manager.dto.analytics.OverdueTasksDTO;
import com.example.task_manager.dto.analytics.UserTaskCompletionDTO;
import com.example.task_manager.service.AnalyticsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/analytics")
@RequiredArgsConstructor
@SecurityRequirement(name = "Bearer Authentication")
@Tag(name = "Analytics", description = "Analytics and reporting endpoints")
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    @GetMapping("/user-completion")
    @Operation(summary = "Get user task completion rate")
    public ResponseEntity<UserTaskCompletionDTO> getUserCompletionRate(
            @RequestParam String userId,
            @AuthenticationPrincipal String requesterId) {
        UserTaskCompletionDTO response = analyticsService.getUserCompletionRate(
                UUID.fromString(userId),
                UUID.fromString(requesterId)
        );
        return ResponseEntity.ok(response);
    }

    @GetMapping("/overdue-tasks")
    @Operation(summary = "Get overdue tasks by workspace")
    public ResponseEntity<OverdueTasksDTO> getOverdueTasksByWorkspace(
            @RequestParam String workspaceId,
            @AuthenticationPrincipal String userId) {
        OverdueTasksDTO response = analyticsService.getOverdueTasksByWorkspace(
                UUID.fromString(workspaceId),
                UUID.fromString(userId)
        );
        return ResponseEntity.ok(response);
    }
}
