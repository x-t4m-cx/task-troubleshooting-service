package ru.redradish.troubleshooting.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import ru.redradish.troubleshooting.task.TaskStatus;

public record TaskRequest(
        @NotBlank(message = "title is required")
        @Size(max = 120, message = "title length must be <= 120")
        String title,
        @Size(max = 1000, message = "description length must be <= 1000")
        String description,
        @NotNull(message = "status is required")
        TaskStatus status
) {
}
