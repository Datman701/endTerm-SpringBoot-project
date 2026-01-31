package com.example.task_manager.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username:noreply@taskmanager.com}")
    private String fromEmail;

    @Async
    public void sendTaskAssignedEmail(String toEmail, String taskTitle, String assignedByName) {
        try {
            log.info("Sending task assigned email to: {}", toEmail);
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(toEmail);
            message.setSubject("New Task Assigned: " + taskTitle);
            message.setText(String.format(
                    "Hello,\n\n" +
                    "You have been assigned a new task:\n\n" +
                    "Task: %s\n" +
                    "Assigned by: %s\n\n" +
                    "Please check your task manager for more details.\n\n" +
                    "Best regards,\n" +
                    "Task Manager Team",
                    taskTitle, assignedByName
            ));
            mailSender.send(message);
            log.info("Task assigned email sent successfully to: {}", toEmail);
        } catch (Exception e) {
            log.error("Failed to send task assigned email to: {}", toEmail, e);
        }
    }

    @Async
    public void sendTaskCompletedEmail(String toEmail, String taskTitle, String completedByName) {
        try {
            log.info("Sending task completed email to: {}", toEmail);
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(toEmail);
            message.setSubject("Task Completed: " + taskTitle);
            message.setText(String.format(
                    "Hello,\n\n" +
                    "A task has been completed:\n\n" +
                    "Task: %s\n" +
                    "Completed by: %s\n\n" +
                    "Great work!\n\n" +
                    "Best regards,\n" +
                    "Task Manager Team",
                    taskTitle, completedByName
            ));
            mailSender.send(message);
            log.info("Task completed email sent successfully to: {}", toEmail);
        } catch (Exception e) {
            log.error("Failed to send task completed email to: {}", toEmail, e);
        }
    }
}
