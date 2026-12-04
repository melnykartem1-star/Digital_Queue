package com.example.digital_queue.dto.user;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Модель відповіді з даними користувача")
public record UserResponse(
        @Schema(description = "Ім'я користувача", example = "Артем")
        String name,

        @Schema(description = "Унікальний ідентифікатор користувача", example = "1")
        Long id
) { }