package com.example.task_manager.controller;

import com.example.task_manager.dto.attachment.AttachmentResponse;
import com.example.task_manager.service.AttachmentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/attachments")
@RequiredArgsConstructor
@SecurityRequirement(name = "Bearer Authentication")
@Tag(name = "Attachments", description = "File attachment endpoints")
public class AttachmentController {

    private final AttachmentService attachmentService;

    @PostMapping("/tasks/{taskId}")
    @Operation(summary = "Upload attachment to task")
    public ResponseEntity<AttachmentResponse> uploadAttachment(
            @PathVariable String taskId,
            @RequestParam("file") MultipartFile file,
            @AuthenticationPrincipal String userId) {
        AttachmentResponse response = attachmentService.uploadAttachment(UUID.fromString(taskId), file, UUID.fromString(userId));
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping("/tasks/{taskId}")
    @Operation(summary = "Get task attachments")
    public ResponseEntity<List<AttachmentResponse>> getTaskAttachments(
            @PathVariable String taskId,
            @AuthenticationPrincipal String userId) {
        List<AttachmentResponse> response = attachmentService.getTaskAttachments(UUID.fromString(taskId), UUID.fromString(userId));
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}/download")
    @Operation(summary = "Download attachment")
    public ResponseEntity<Resource> downloadAttachment(
            @PathVariable String id,
            @AuthenticationPrincipal String userId) {
        Resource resource = attachmentService.downloadAttachment(UUID.fromString(id), UUID.fromString(userId));
        String filename = attachmentService.getFileName(UUID.fromString(id));

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .body(resource);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete attachment")
    public ResponseEntity<Void> deleteAttachment(
            @PathVariable String id,
            @AuthenticationPrincipal String userId) {
        attachmentService.deleteAttachment(UUID.fromString(id), UUID.fromString(userId));
        return ResponseEntity.noContent().build();
    }
}
