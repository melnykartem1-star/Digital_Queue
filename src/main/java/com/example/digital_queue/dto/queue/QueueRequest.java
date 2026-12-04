package com.example.digital_queue.dto.queue;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "Модель запиту для створення або повного оновлення електронної черги")
public record QueueRequest(
        @Schema(description = "Назва електронної черги", example = "Черга в ЦНАП", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "Назва черги не може бути порожньою")
        String title
) { }