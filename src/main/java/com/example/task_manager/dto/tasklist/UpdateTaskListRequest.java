package com.example.task_manager.dto.tasklist;

import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdateTaskListRequest {

    @Size(min = 2, max = 100, message = "Task list name must be between 2 and 100 characters")
    private String name;

    private Integer position;
}
