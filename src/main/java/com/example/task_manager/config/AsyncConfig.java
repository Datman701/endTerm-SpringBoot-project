package com.example.task_manager.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;

@Configuration
@EnableAsync
public class AsyncConfig {
    // Thread pool configuration is done in application.yaml
    // This class enables async method execution
}
