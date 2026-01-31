package com.example.task_manager.service;

import com.example.task_manager.dto.workspace.AddMemberRequest;
import com.example.task_manager.dto.workspace.CreateWorkspaceRequest;
import com.example.task_manager.dto.workspace.WorkspaceMemberResponse;
import com.example.task_manager.dto.workspace.WorkspaceResponse;
import com.example.task_manager.exception.ResourceNotFoundException;
import com.example.task_manager.exception.UnauthorizedException;
import com.example.task_manager.model.User;
import com.example.task_manager.model.Workspace;
import com.example.task_manager.model.WorkspaceMember;
import com.example.task_manager.model.WorkspaceMemberRole;
import com.example.task_manager.repository.TaskRepository;
import com.example.task_manager.repository.UserRepository;
import com.example.task_manager.repository.WorkspaceMemberRepository;
import com.example.task_manager.repository.WorkspaceRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class WorkspaceService {

    private final WorkspaceRepository workspaceRepository;
    private final WorkspaceMemberRepository workspaceMemberRepository;
    private final UserRepository userRepository;
    private final TaskRepository taskRepository;

    @Transactional
    public WorkspaceResponse createWorkspace(CreateWorkspaceRequest request, UUID ownerId) {
        log.info("Creating workspace: {} for user: {}", request.getName(), ownerId);

        User owner = userRepository.findById(ownerId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Workspace workspace = new Workspace();
        workspace.setName(request.getName());
        workspace.setDescription(request.getDescription());
        workspace.setOwner(owner);

        workspace = workspaceRepository.save(workspace);

        // Add owner as a workspace member
        WorkspaceMember member = new WorkspaceMember();
        member.setWorkspace(workspace);
        member.setUser(owner);
        member.setRole(WorkspaceMemberRole.OWNER);
        workspaceMemberRepository.save(member);

        log.info("Workspace created with ID: {}", workspace.getId());
        return mapToResponse(workspace);
    }

    @Transactional(readOnly = true)
    public WorkspaceResponse getWorkspaceById(UUID workspaceId, UUID userId) {
        log.info("Fetching workspace: {}", workspaceId);
        Workspace workspace = workspaceRepository.findById(workspaceId)
                .orElseThrow(() -> new ResourceNotFoundException("Workspace not found"));

        validateWorkspaceAccess(workspaceId, userId);
        return mapToResponse(workspace);
    }

    @Transactional(readOnly = true)
    public List<WorkspaceResponse> getUserWorkspaces(UUID userId) {
        log.info("Fetching workspaces for user: {}", userId);
        List<WorkspaceMember> memberships = workspaceMemberRepository.findByUserId(userId);
        return memberships.stream()
                .map(member -> mapToResponse(member.getWorkspace()))
                .collect(Collectors.toList());
    }

    @Transactional
    public WorkspaceResponse updateWorkspace(UUID workspaceId, CreateWorkspaceRequest request, UUID userId) {
        log.info("Updating workspace: {}", workspaceId);
        Workspace workspace = workspaceRepository.findById(workspaceId)
                .orElseThrow(() -> new ResourceNotFoundException("Workspace not found"));

        validateWorkspaceOwner(workspaceId, userId);

        if (request.getName() != null) {
            workspace.setName(request.getName());
        }
        if (request.getDescription() != null) {
            workspace.setDescription(request.getDescription());
        }

        workspace = workspaceRepository.save(workspace);
        log.info("Workspace updated: {}", workspaceId);
        return mapToResponse(workspace);
    }

    @Transactional
    public void deleteWorkspace(UUID workspaceId, UUID userId) {
        log.info("Deleting workspace: {}", workspaceId);
        Workspace workspace = workspaceRepository.findById(workspaceId)
                .orElseThrow(() -> new ResourceNotFoundException("Workspace not found"));

        validateWorkspaceOwner(workspaceId, userId);

        workspaceRepository.delete(workspace);
        log.info("Workspace deleted: {}", workspaceId);
    }

    @Transactional
    public WorkspaceMemberResponse addMember(UUID workspaceId, AddMemberRequest request, UUID userId) {
        log.info("Adding member to workspace: {}", workspaceId);

        validateWorkspaceOwner(workspaceId, userId);

        Workspace workspace = workspaceRepository.findById(workspaceId)
                .orElseThrow(() -> new ResourceNotFoundException("Workspace not found"));

        User user;
        if (request.getUserId() != null && !request.getUserId().isEmpty()) {
            // Find by userId if provided
            user = userRepository.findById(UUID.fromString(request.getUserId()))
                    .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + request.getUserId()));
        } else if (request.getUserEmail() != null && !request.getUserEmail().isEmpty()) {
            // Find by email
            user = userRepository.findByEmail(request.getUserEmail())
                    .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + request.getUserEmail()));
        } else {
            throw new IllegalArgumentException("Either userId or userEmail must be provided");
        }

        WorkspaceMember member = new WorkspaceMember();
        member.setWorkspace(workspace);
        member.setUser(user);
        member.setRole(WorkspaceMemberRole.MEMBER);

        member = workspaceMemberRepository.save(member);
        log.info("Member added to workspace: {}", workspaceId);
        return mapToMemberResponse(member);
    }

    @Transactional(readOnly = true)
    public List<WorkspaceMemberResponse> getWorkspaceMembers(UUID workspaceId, UUID userId) {
        log.info("Fetching members for workspace: {}", workspaceId);
        validateWorkspaceAccess(workspaceId, userId);

        List<WorkspaceMember> members = workspaceMemberRepository.findByWorkspaceId(workspaceId);
        return members.stream()
                .map(this::mapToMemberResponse)
                .collect(Collectors.toList());
    }

    public void validateWorkspaceAccess(UUID workspaceId, UUID userId) {
        workspaceMemberRepository.findByWorkspaceIdAndUserId(workspaceId, userId)
                .orElseThrow(() -> new UnauthorizedException("You don't have access to this workspace"));
    }

    private void validateWorkspaceOwner(UUID workspaceId, UUID userId) {
        WorkspaceMember member = workspaceMemberRepository.findByWorkspaceIdAndUserId(workspaceId, userId)
                .orElseThrow(() -> new UnauthorizedException("You don't have access to this workspace"));

        if (member.getRole() != WorkspaceMemberRole.OWNER) {
            throw new UnauthorizedException("Only workspace owner can perform this action");
        }
    }

    @Transactional
    @CacheEvict(value = "workspaces", allEntries = true)
    public void removeMemberByUserId(UUID workspaceId, UUID userIdToRemove, UUID requesterId) {
        log.info("Removing user {} from workspace {}", userIdToRemove, workspaceId);

        // Validate workspace access
        validateWorkspaceOwner(workspaceId, requesterId);

        Workspace workspace = workspaceRepository.findById(workspaceId)
                .orElseThrow(() -> new ResourceNotFoundException("Workspace not found"));

        // Cannot remove the owner
        if (workspace.getOwner().getId().equals(userIdToRemove)) {
            throw new UnauthorizedException("Cannot remove workspace owner");
        }

        // Find and remove the member by user ID
        WorkspaceMember member = workspaceMemberRepository
                .findByWorkspaceIdAndUserId(workspaceId, userIdToRemove)
                .orElseThrow(() -> new ResourceNotFoundException("Member not found in workspace"));

        // Unassign all tasks assigned to this user in this workspace
        // Find all tasks in the workspace boards that are assigned to this user
        List<com.example.task_manager.model.Task> assignedTasks = taskRepository.findAll().stream()
                .filter(task -> task.getAssignedTo() != null
                        && task.getAssignedTo().getId().equals(userIdToRemove)
                        && task.getTaskList().getBoard().getWorkspace().getId().equals(workspaceId))
                .toList();

        if (!assignedTasks.isEmpty()) {
            log.info("Unassigning {} task(s) from removed user {}", assignedTasks.size(), userIdToRemove);
            assignedTasks.forEach(task -> {
                task.setAssignedTo(null);
                taskRepository.save(task);
            });
        }
        // Note: Tasks created by the removed user are kept for audit trail

        workspaceMemberRepository.delete(member);
        log.info("Member removed successfully. {} tasks were unassigned.", assignedTasks.size());
    }

    private WorkspaceResponse mapToResponse(Workspace workspace) {
        return new WorkspaceResponse(
                workspace.getId().toString(),
                workspace.getName(),
                workspace.getDescription(),
                workspace.getOwner().getId().toString(),
                workspace.getOwner().getName(),
                workspace.getCreatedAt()
        );
    }

    private WorkspaceMemberResponse mapToMemberResponse(WorkspaceMember member) {
        return new WorkspaceMemberResponse(
                member.getId().toString(),
                member.getUser().getId().toString(),
                member.getUser().getName(),
                member.getUser().getEmail(),
                member.getRole()
        );
    }
}
