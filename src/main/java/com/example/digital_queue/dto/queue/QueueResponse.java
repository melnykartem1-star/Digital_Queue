package com.example.digital_queue.dto.queue;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Модель відповіді з детальною інформацією про електронну чергу")
public record QueueResponse(
        @Schema(description = "Унікальний ідентифікатор черги", example = "1")
        Long id,

        @Schema(description = "Назва черги", example = "Черга в ЦНАП")
        String title,

        @Schema(description = "Ідентифікатор користувача-власника черги", example = "1")
        Long ownerId,

        @Schema(description = "Ім'я власника черги", example = "Артем")
        String ownerName,

        @Schema(description = "Статус черги", example = "false")
        boolean isClosed,

        @Schema(description = "Поточна кількість активних учасників у черзі", example = "3")
        int totalParticipants
) { }
