package com.example.springbootissue50631;

import jakarta.validation.constraints.NotNull;
import reactor.util.retry.Retry;

public class MyReactiveBean {
    private final Retry retry;
    private final HealthErrorHandler healthErrorHandler;

    public MyReactiveBean(@NotNull Retry retry, @NotNull HealthErrorHandler healthErrorHandler) {
        this.retry = retry;
        this.healthErrorHandler = healthErrorHandler;
    }

    public MyReactiveBean(@NotNull Retry retry) {
        this(retry, HealthErrorHandler.DEFAULT);
    }
}

