package com.example.digital_queue.dto.queue_place;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Модель запиту для реєстрації користувача в електронній черзі")
public record QueuePlaceRequest(
        @Schema(description = "Ідентифікатор користувача, який займає місце в черзі", example = "2")
        Long userId,

        @Schema(description = "Ідентифікатор електронної черги", example = "1")
        Long queueId
) { }