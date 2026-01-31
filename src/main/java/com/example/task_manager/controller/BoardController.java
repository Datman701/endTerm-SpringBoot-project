package com.example.task_manager.controller;

import com.example.task_manager.dto.board.BoardResponse;
import com.example.task_manager.dto.board.CreateBoardRequest;
import com.example.task_manager.dto.board.UpdateBoardRequest;
import com.example.task_manager.service.BoardService;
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
@RequestMapping("/api/boards")
@RequiredArgsConstructor
@SecurityRequirement(name = "Bearer Authentication")
@Tag(name = "Boards", description = "Board management endpoints")
public class BoardController {

    private final BoardService boardService;

    @PostMapping
    @Operation(summary = "Create a new board")
    public ResponseEntity<BoardResponse> createBoard(
            @Valid @RequestBody CreateBoardRequest request,
            @AuthenticationPrincipal String userId) {
        BoardResponse response = boardService.createBoard(request, UUID.fromString(userId));
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get board by ID")
    public ResponseEntity<BoardResponse> getBoardById(
            @PathVariable String id,
            @AuthenticationPrincipal String userId) {
        BoardResponse response = boardService.getBoardById(UUID.fromString(id), UUID.fromString(userId));
        return ResponseEntity.ok(response);
    }

    @GetMapping
    @Operation(summary = "Get boards by workspace")
    public ResponseEntity<List<BoardResponse>> getBoardsByWorkspace(
            @RequestParam String workspaceId,
            @AuthenticationPrincipal String userId) {
        List<BoardResponse> response = boardService.getBoardsByWorkspace(UUID.fromString(workspaceId), UUID.fromString(userId));
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update board")
    public ResponseEntity<BoardResponse> updateBoard(
            @PathVariable String id,
            @Valid @RequestBody UpdateBoardRequest request,
            @AuthenticationPrincipal String userId) {
        BoardResponse response = boardService.updateBoard(UUID.fromString(id), request, UUID.fromString(userId));
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete board")
    public ResponseEntity<Void> deleteBoard(
            @PathVariable String id,
            @AuthenticationPrincipal String userId) {
        boardService.deleteBoard(UUID.fromString(id), UUID.fromString(userId));
        return ResponseEntity.noContent().build();
    }
}
