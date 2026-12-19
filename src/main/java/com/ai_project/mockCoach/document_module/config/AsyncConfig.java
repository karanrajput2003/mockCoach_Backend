package com.ai_project.mockCoach.document_module.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;

import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

@Configuration
@EnableAsync
public class AsyncConfig {

    @Bean(name = "documentExecutor")
    public Executor documentExecutor() {
        return Executors.newFixedThreadPool(4);
    }
}