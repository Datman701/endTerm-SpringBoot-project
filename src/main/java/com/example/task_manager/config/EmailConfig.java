package com.example.task_manager.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;

@Configuration
public class EmailConfig {

    // JavaMailSender is already auto-configured by Spring Boot
    // based on application.yaml properties
    // This class can be used for additional email configuration if needed
}
