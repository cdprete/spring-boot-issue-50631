package com.example.springbootissue50631;

import jakarta.validation.constraints.NotNull;
import org.springframework.boot.health.contributor.Health;
import org.springframework.boot.health.contributor.Health.Builder;

public interface HealthErrorHandler {
    HealthErrorHandler DEFAULT = (ex, builder) -> builder.down(ex).build();

    @NotNull
    Health handle(@NotNull Throwable ex, @NotNull Builder builder);
}