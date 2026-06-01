package com.example.springbootissue50631;

import jakarta.validation.constraints.NotNull;
import org.springframework.core.retry.RetryTemplate;

public class MyServletBean {
    private final RetryTemplate retryTemplate;
    private final HealthErrorHandler healthErrorHandler;

    public MyServletBean(@NotNull RetryTemplate retryTemplate, @NotNull HealthErrorHandler healthErrorHandler) {
        this.retryTemplate = retryTemplate;
        this.healthErrorHandler = healthErrorHandler;
    }

    public MyServletBean(@NotNull RetryTemplate retryTemplate) {
        this(retryTemplate, HealthErrorHandler.DEFAULT);
    }
}