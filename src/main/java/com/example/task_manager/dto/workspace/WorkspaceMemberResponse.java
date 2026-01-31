package com.example.task_manager.dto.workspace;

import com.example.task_manager.model.WorkspaceMemberRole;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class WorkspaceMemberResponse {
    private String id;
    private String userId;
    private String userName;
    private String userEmail;
    private WorkspaceMemberRole role;
}
