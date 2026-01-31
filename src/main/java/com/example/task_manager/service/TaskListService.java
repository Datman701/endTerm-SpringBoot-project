package com.example.task_manager.service;

import com.example.task_manager.dto.tasklist.CreateTaskListRequest;
import com.example.task_manager.dto.tasklist.TaskListResponse;
import com.example.task_manager.dto.tasklist.UpdateTaskListRequest;
import com.example.task_manager.exception.ResourceNotFoundException;
import com.example.task_manager.model.Board;
import com.example.task_manager.model.TaskList;
import com.example.task_manager.repository.BoardRepository;
import com.example.task_manager.repository.TaskListRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class TaskListService {

    private final TaskListRepository taskListRepository;
    private final BoardRepository boardRepository;
    private final WorkspaceService workspaceService;

    @Transactional
    public TaskListResponse createTaskList(CreateTaskListRequest request, UUID userId) {
        log.info("Creating task list: {} in board: {}", request.getName(), request.getBoardId());

        UUID boardId = UUID.fromString(request.getBoardId());
        Board board = boardRepository.findById(boardId)
                .orElseThrow(() -> new ResourceNotFoundException("Board not found"));

        workspaceService.validateWorkspaceAccess(board.getWorkspace().getId(), userId);

        TaskList taskList = new TaskList();
        taskList.setBoard(board);
        taskList.setName(request.getName());
        taskList.setPosition(request.getPosition() != null ? request.getPosition() : 0);

        taskList = taskListRepository.save(taskList);
        log.info("Task list created with ID: {}", taskList.getId());
        return mapToResponse(taskList);
    }

    @Transactional(readOnly = true)
    public TaskListResponse getTaskListById(UUID taskListId, UUID userId) {
        log.info("Fetching task list: {}", taskListId);
        TaskList taskList = taskListRepository.findById(taskListId)
                .orElseThrow(() -> new ResourceNotFoundException("Task list not found"));

        workspaceService.validateWorkspaceAccess(taskList.getBoard().getWorkspace().getId(), userId);
        return mapToResponse(taskList);
    }

    @Transactional(readOnly = true)
    public List<TaskListResponse> getTaskListsByBoard(UUID boardId, UUID userId) {
        log.info("Fetching task lists for board: {}", boardId);

        Board board = boardRepository.findById(boardId)
                .orElseThrow(() -> new ResourceNotFoundException("Board not found"));

        workspaceService.validateWorkspaceAccess(board.getWorkspace().getId(), userId);

        List<TaskList> taskLists = taskListRepository.findByBoardIdOrderByPosition(boardId);
        return taskLists.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public TaskListResponse updateTaskList(UUID taskListId, UpdateTaskListRequest request, UUID userId) {
        log.info("Updating task list: {}", taskListId);
        TaskList taskList = taskListRepository.findById(taskListId)
                .orElseThrow(() -> new ResourceNotFoundException("Task list not found"));

        workspaceService.validateWorkspaceAccess(taskList.getBoard().getWorkspace().getId(), userId);

        if (request.getName() != null) {
            taskList.setName(request.getName());
        }
        if (request.getPosition() != null) {
            taskList.setPosition(request.getPosition());
        }

        taskList = taskListRepository.save(taskList);
        log.info("Task list updated: {}", taskListId);
        return mapToResponse(taskList);
    }

    @Transactional
    public void deleteTaskList(UUID taskListId, UUID userId) {
        log.info("Deleting task list: {}", taskListId);
        TaskList taskList = taskListRepository.findById(taskListId)
                .orElseThrow(() -> new ResourceNotFoundException("Task list not found"));

        workspaceService.validateWorkspaceAccess(taskList.getBoard().getWorkspace().getId(), userId);

        taskListRepository.delete(taskList);
        log.info("Task list deleted: {}", taskListId);
    }

    public TaskList findById(UUID taskListId) {
        return taskListRepository.findById(taskListId)
                .orElseThrow(() -> new ResourceNotFoundException("Task list not found"));
    }

    private TaskListResponse mapToResponse(TaskList taskList) {
        return new TaskListResponse(
                taskList.getId().toString(),
                taskList.getBoard().getId().toString(),
                taskList.getName(),
                taskList.getPosition()
        );
    }
}
