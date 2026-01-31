package com.example.task_manager.dto.attachment;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AttachmentResponse {
    private String id;
    private String taskId;
    private String fileName;
    private String fileUrl;
    private String uploadedById;
    private String uploadedByName;
    private LocalDateTime uploadedAt;
}
