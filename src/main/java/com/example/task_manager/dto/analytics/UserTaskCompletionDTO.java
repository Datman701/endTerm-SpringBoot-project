package com.example.task_manager.dto.analytics;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserTaskCompletionDTO {
    private String userId;
    private String userName;
    private Long totalTasks;
    private Long completedTasks;
    private Double completionRate;
}
