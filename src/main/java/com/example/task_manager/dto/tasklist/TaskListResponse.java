package com.example.task_manager.dto.tasklist;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TaskListResponse {
    private String id;
    private String boardId;
    private String name;
    private Integer position;
}
