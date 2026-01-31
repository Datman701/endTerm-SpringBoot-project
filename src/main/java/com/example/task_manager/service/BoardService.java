package com.example.task_manager.service;

import com.example.task_manager.dto.board.BoardResponse;
import com.example.task_manager.dto.board.CreateBoardRequest;
import com.example.task_manager.dto.board.UpdateBoardRequest;
import com.example.task_manager.exception.ResourceNotFoundException;
import com.example.task_manager.model.Board;
import com.example.task_manager.model.User;
import com.example.task_manager.model.Workspace;
import com.example.task_manager.repository.BoardRepository;
import com.example.task_manager.repository.UserRepository;
import com.example.task_manager.repository.WorkspaceRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class BoardService {

    private final BoardRepository boardRepository;
    private final WorkspaceRepository workspaceRepository;
    private final UserRepository userRepository;
    private final WorkspaceService workspaceService;

    @Transactional
    @CacheEvict(value = "boards", allEntries = true)
    public BoardResponse createBoard(CreateBoardRequest request, UUID userId) {
        log.info("Creating board: {} in workspace: {}", request.getName(), request.getWorkspaceId());

        UUID workspaceId = UUID.fromString(request.getWorkspaceId());
        workspaceService.validateWorkspaceAccess(workspaceId, userId);

        Workspace workspace = workspaceRepository.findById(workspaceId)
                .orElseThrow(() -> new ResourceNotFoundException("Workspace not found"));

        User creator = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Board board = new Board();
        board.setWorkspace(workspace);
        board.setName(request.getName());
        board.setDescription(request.getDescription());
        board.setCreatedBy(creator);

        board = boardRepository.save(board);
        log.info("Board created with ID: {}", board.getId());
        return mapToResponse(board);
    }

    @Transactional(readOnly = true)
    @Cacheable(value = "boards", key = "#boardId")
    public BoardResponse getBoardById(UUID boardId, UUID userId) {
        log.info("Fetching board: {}", boardId);
        Board board = boardRepository.findById(boardId)
                .orElseThrow(() -> new ResourceNotFoundException("Board not found"));

        workspaceService.validateWorkspaceAccess(board.getWorkspace().getId(), userId);
        return mapToResponse(board);
    }

    @Transactional(readOnly = true)
    public List<BoardResponse> getBoardsByWorkspace(UUID workspaceId, UUID userId) {
        log.info("Fetching boards for workspace: {}", workspaceId);
        workspaceService.validateWorkspaceAccess(workspaceId, userId);

        List<Board> boards = boardRepository.findByWorkspaceId(workspaceId);
        return boards.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    @CacheEvict(value = "boards", key = "#boardId")
    public BoardResponse updateBoard(UUID boardId, UpdateBoardRequest request, UUID userId) {
        log.info("Updating board: {}", boardId);
        Board board = boardRepository.findById(boardId)
                .orElseThrow(() -> new ResourceNotFoundException("Board not found"));

        workspaceService.validateWorkspaceAccess(board.getWorkspace().getId(), userId);

        if (request.getName() != null) {
            board.setName(request.getName());
        }
        if (request.getDescription() != null) {
            board.setDescription(request.getDescription());
        }

        board = boardRepository.save(board);
        log.info("Board updated: {}", boardId);
        return mapToResponse(board);
    }

    @Transactional
    @CacheEvict(value = "boards", key = "#boardId")
    public void deleteBoard(UUID boardId, UUID userId) {
        log.info("Deleting board: {}", boardId);
        Board board = boardRepository.findById(boardId)
                .orElseThrow(() -> new ResourceNotFoundException("Board not found"));

        workspaceService.validateWorkspaceAccess(board.getWorkspace().getId(), userId);

        boardRepository.delete(board);
        log.info("Board deleted: {}", boardId);
    }

    public Board findById(UUID boardId) {
        return boardRepository.findById(boardId)
                .orElseThrow(() -> new ResourceNotFoundException("Board not found"));
    }

    private BoardResponse mapToResponse(Board board) {
        return new BoardResponse(
                board.getId().toString(),
                board.getWorkspace().getId().toString(),
                board.getName(),
                board.getDescription(),
                board.getCreatedBy().getId().toString(),
                board.getCreatedBy().getName(),
                board.getCreatedAt()
        );
    }
}
