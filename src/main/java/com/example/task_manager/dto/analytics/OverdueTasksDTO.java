package com.example.task_manager.dto.analytics;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OverdueTasksDTO {
    private String workspaceId;
    private String workspaceName;
    private Long overdueTasksCount;
}
