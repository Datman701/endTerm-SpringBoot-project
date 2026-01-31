package com.example.task_manager.controller;

import com.example.task_manager.dto.tasklist.CreateTaskListRequest;
import com.example.task_manager.dto.tasklist.TaskListResponse;
import com.example.task_manager.dto.tasklist.UpdateTaskListRequest;
import com.example.task_manager.service.TaskListService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/tasklists")
@RequiredArgsConstructor
@SecurityRequirement(name = "Bearer Authentication")
@Tag(name = "Task Lists", description = "Task list management endpoints")
public class TaskListController {

    private final TaskListService taskListService;

    @PostMapping
    @Operation(summary = "Create a new task list")
    public ResponseEntity<TaskListResponse> createTaskList(
            @Valid @RequestBody CreateTaskListRequest request,
            @AuthenticationPrincipal String userId) {
        TaskListResponse response = taskListService.createTaskList(request, UUID.fromString(userId));
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get task list by ID")
    public ResponseEntity<TaskListResponse> getTaskListById(
            @PathVariable String id,
            @AuthenticationPrincipal String userId) {
        TaskListResponse response = taskListService.getTaskListById(UUID.fromString(id), UUID.fromString(userId));
        return ResponseEntity.ok(response);
    }

    @GetMapping
    @Operation(summary = "Get task lists by board")
    public ResponseEntity<List<TaskListResponse>> getTaskListsByBoard(
            @RequestParam String boardId,
            @AuthenticationPrincipal String userId) {
        List<TaskListResponse> response = taskListService.getTaskListsByBoard(UUID.fromString(boardId), UUID.fromString(userId));
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update task list")
    public ResponseEntity<TaskListResponse> updateTaskList(
            @PathVariable String id,
            @Valid @RequestBody UpdateTaskListRequest request,
            @AuthenticationPrincipal String userId) {
        TaskListResponse response = taskListService.updateTaskList(UUID.fromString(id), request, UUID.fromString(userId));
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete task list")
    public ResponseEntity<Void> deleteTaskList(
            @PathVariable String id,
            @AuthenticationPrincipal String userId) {
        taskListService.deleteTaskList(UUID.fromString(id), UUID.fromString(userId));
        return ResponseEntity.noContent().build();
    }
}
