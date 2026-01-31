package com.example.task_manager.dto.task;

import com.example.task_manager.model.Priority;
import com.example.task_manager.model.TaskStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TaskFilterRequest {
    private TaskStatus status;
    private Priority priority;
    private String assignedToId;
    private LocalDate dueDateFrom;
    private LocalDate dueDateTo;
    private String boardId;
}
