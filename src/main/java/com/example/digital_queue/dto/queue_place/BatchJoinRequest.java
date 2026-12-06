package com.example.digital_queue.dto.queue_place;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

@Schema(description = "Запит на груповий запис користувачів у чергу")
public record BatchJoinRequest(
        @Schema(description = "Список ідентифікаторів користувачів", example = "[5, 6]")
        @NotEmpty(message = "Список ідентифікаторів користувачів не може бути порожнім")
        List<Long> userIds
) { }