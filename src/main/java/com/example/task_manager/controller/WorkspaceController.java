package com.example.task_manager.controller;

import com.example.task_manager.dto.workspace.AddMemberRequest;
import com.example.task_manager.dto.workspace.CreateWorkspaceRequest;
import com.example.task_manager.dto.workspace.WorkspaceMemberResponse;
import com.example.task_manager.dto.workspace.WorkspaceResponse;
import com.example.task_manager.service.WorkspaceService;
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
@RequestMapping("/api/workspaces")
@RequiredArgsConstructor
@SecurityRequirement(name = "Bearer Authentication")
@Tag(name = "Workspaces", description = "Workspace management endpoints")
public class WorkspaceController {

    private final WorkspaceService workspaceService;

    @PostMapping
    @Operation(summary = "Create a new workspace")
    public ResponseEntity<WorkspaceResponse> createWorkspace(
            @Valid @RequestBody CreateWorkspaceRequest request,
            @AuthenticationPrincipal String userId) {
        WorkspaceResponse response = workspaceService.createWorkspace(request, UUID.fromString(userId));
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get workspace by ID")
    public ResponseEntity<WorkspaceResponse> getWorkspaceById(
            @PathVariable String id,
            @AuthenticationPrincipal String userId) {
        WorkspaceResponse response = workspaceService.getWorkspaceById(UUID.fromString(id), UUID.fromString(userId));
        return ResponseEntity.ok(response);
    }

    @GetMapping
    @Operation(summary = "Get all user workspaces")
    public ResponseEntity<List<WorkspaceResponse>> getUserWorkspaces(
            @AuthenticationPrincipal String userId) {
        List<WorkspaceResponse> response = workspaceService.getUserWorkspaces(UUID.fromString(userId));
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update workspace")
    public ResponseEntity<WorkspaceResponse> updateWorkspace(
            @PathVariable String id,
            @Valid @RequestBody CreateWorkspaceRequest request,
            @AuthenticationPrincipal String userId) {
        WorkspaceResponse response = workspaceService.updateWorkspace(UUID.fromString(id), request, UUID.fromString(userId));
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete workspace")
    public ResponseEntity<Void> deleteWorkspace(
            @PathVariable String id,
            @AuthenticationPrincipal String userId) {
        workspaceService.deleteWorkspace(UUID.fromString(id), UUID.fromString(userId));
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/members")
    @Operation(summary = "Add member to workspace")
    public ResponseEntity<WorkspaceMemberResponse> addMember(
            @PathVariable String id,
            @Valid @RequestBody AddMemberRequest request,
            @AuthenticationPrincipal String userId) {
        WorkspaceMemberResponse response = workspaceService.addMember(UUID.fromString(id), request, UUID.fromString(userId));
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping("/{id}/members")
    @Operation(summary = "Get workspace members")
    public ResponseEntity<List<WorkspaceMemberResponse>> getWorkspaceMembers(
            @PathVariable String id,
            @AuthenticationPrincipal String userId) {
        List<WorkspaceMemberResponse> response = workspaceService.getWorkspaceMembers(UUID.fromString(id), UUID.fromString(userId));
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{workspaceId}/members/{memberId}")
    @Operation(summary = "Remove member from workspace", description = "memberId can be either the WorkspaceMember ID or the User ID")
    public ResponseEntity<Void> removeMember(
            @PathVariable String workspaceId,
            @PathVariable String memberId,
            @AuthenticationPrincipal String userId) {
        workspaceService.removeMemberByUserId(UUID.fromString(workspaceId), UUID.fromString(memberId), UUID.fromString(userId));
        return ResponseEntity.noContent().build();
    }
}
