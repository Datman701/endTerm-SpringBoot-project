package com.example.task_manager.service;

import com.example.task_manager.dto.attachment.AttachmentResponse;
import com.example.task_manager.exception.ResourceNotFoundException;
import com.example.task_manager.exception.ValidationException;
import com.example.task_manager.model.Attachment;
import com.example.task_manager.model.Task;
import com.example.task_manager.model.User;
import com.example.task_manager.repository.AttachmentRepository;
import com.example.task_manager.repository.TaskRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class AttachmentService {

    private final AttachmentRepository attachmentRepository;
    private final TaskRepository taskRepository;
    private final UserService userService;
    private final WorkspaceService workspaceService;

    @Value("${file.upload.dir}")
    private String uploadDir;

    @Transactional
    public AttachmentResponse uploadAttachment(UUID taskId, MultipartFile file, UUID userId) {
        log.info("Uploading attachment for task: {}", taskId);

        if (file.isEmpty()) {
            throw new ValidationException("File is empty");
        }

        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found"));

        workspaceService.validateWorkspaceAccess(task.getTaskList().getBoard().getWorkspace().getId(), userId);

        User uploader = userService.findById(userId);

        try {
            // Create upload directory if not exists
            Path uploadPath = Paths.get(uploadDir);
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }

            // Generate unique filename
            String originalFilename = file.getOriginalFilename();
            String filename = taskId + "_" + System.currentTimeMillis() + "_" + originalFilename;
            Path filePath = uploadPath.resolve(filename);

            // Save file
            Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);
            log.info("File saved: {}", filename);

            // Save attachment metadata
            Attachment attachment = new Attachment();
            attachment.setTask(task);
            attachment.setFileName(originalFilename);
            attachment.setFileUrl(filename);
            attachment.setUploadedBy(uploader);

            attachment = attachmentRepository.save(attachment);
            log.info("Attachment created with ID: {}", attachment.getId());

            return mapToResponse(attachment);

        } catch (IOException e) {
            log.error("Failed to upload file", e);
            throw new ValidationException("Failed to upload file: " + e.getMessage());
        }
    }

    @Transactional(readOnly = true)
    public List<AttachmentResponse> getTaskAttachments(UUID taskId, UUID userId) {
        log.info("Fetching attachments for task: {}", taskId);

        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found"));

        workspaceService.validateWorkspaceAccess(task.getTaskList().getBoard().getWorkspace().getId(), userId);

        List<Attachment> attachments = attachmentRepository.findByTaskId(taskId);
        return attachments.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public Resource downloadAttachment(UUID attachmentId, UUID userId) {
        log.info("Downloading attachment: {}", attachmentId);

        Attachment attachment = attachmentRepository.findById(attachmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Attachment not found"));

        workspaceService.validateWorkspaceAccess(
                attachment.getTask().getTaskList().getBoard().getWorkspace().getId(), userId);

        try {
            Path filePath = Paths.get(uploadDir).resolve(attachment.getFileUrl());
            Resource resource = new UrlResource(filePath.toUri());

            if (resource.exists() && resource.isReadable()) {
                return resource;
            } else {
                throw new ResourceNotFoundException("File not found: " + attachment.getFileName());
            }
        } catch (Exception e) {
            log.error("Failed to download file", e);
            throw new ResourceNotFoundException("Failed to download file: " + e.getMessage());
        }
    }

    @Transactional
    public void deleteAttachment(UUID attachmentId, UUID userId) {
        log.info("Deleting attachment: {}", attachmentId);

        Attachment attachment = attachmentRepository.findById(attachmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Attachment not found"));

        workspaceService.validateWorkspaceAccess(
                attachment.getTask().getTaskList().getBoard().getWorkspace().getId(), userId);

        try {
            // Delete file from filesystem
            Path filePath = Paths.get(uploadDir).resolve(attachment.getFileUrl());
            Files.deleteIfExists(filePath);

            // Delete attachment record
            attachmentRepository.delete(attachment);
            log.info("Attachment deleted: {}", attachmentId);
        } catch (IOException e) {
            log.error("Failed to delete file", e);
            throw new ValidationException("Failed to delete file: " + e.getMessage());
        }
    }

    public String getFileName(UUID attachmentId) {
        Attachment attachment = attachmentRepository.findById(attachmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Attachment not found"));
        return attachment.getFileName();
    }

    private AttachmentResponse mapToResponse(Attachment attachment) {
        return new AttachmentResponse(
                attachment.getId().toString(),
                attachment.getTask().getId().toString(),
                attachment.getFileName(),
                attachment.getFileUrl(),
                attachment.getUploadedBy().getId().toString(),
                attachment.getUploadedBy().getName(),
                attachment.getUploadedAt()
        );
    }
}
