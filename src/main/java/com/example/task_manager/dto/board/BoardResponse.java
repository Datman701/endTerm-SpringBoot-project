package com.example.task_manager.dto.board;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BoardResponse {
    private String id;
    private String workspaceId;
    private String name;
    private String description;
    private String createdById;
    private String createdByName;
    private LocalDateTime createdAt;
}
