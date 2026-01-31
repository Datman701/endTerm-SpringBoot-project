package com.example.task_manager.dto.tasklist;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateTaskListRequest {

    @NotBlank(message = "Task list name is required")
    @Size(min = 2, max = 100, message = "Task list name must be between 2 and 100 characters")
    private String name;

    @NotBlank(message = "Board ID is required")
    private String boardId;

    private Integer position;
}
