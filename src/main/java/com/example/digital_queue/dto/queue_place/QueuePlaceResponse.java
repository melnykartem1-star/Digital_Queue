package com.example.digital_queue.dto.queue_place;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Модель відповіді з інформацією про місце учасника в черзі")
public record QueuePlaceResponse(
        @Schema(description = "Унікальний ідентифікатор запису місця в черзі", example = "10")
        Long id,

        @Schema(description = "Ідентифікатор користувача-учасника", example = "2")
        Long userId,

        @Schema(description = "Ідентифікатор черги", example = "1")
        Long queueId,

        @Schema(description = "Ім'я учасника черги", example = "Максим")
        String userName,

        @Schema(description = "Назва черги", example = "Черга в ЦНАП")
        String queueTitle,

        @Schema(description = "Незмінний порядковий номер талона учасника", example = "4")
        int position,

        @Schema(description = "Кількість активних учасників попереду в черзі", example = "2")
        int peopleAhead
) { }