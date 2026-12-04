package com.example.digital_queue.dto.user;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "Модель запиту для створення або оновлення користувача")
public record UserRequest(
        @Schema(description = "Ім'я користувача", example = "Артем", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "Ім'я користувача не може бути порожнім")
        String name
) { }