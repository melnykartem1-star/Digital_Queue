package com.example.digital_queue.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

@Schema(description = "Стандартизована відповідь з інформацією про помилку")
public record ErrorResponse(
        @Schema(description = "HTTP-код стану помилки", example = "404")
        int status,

        @Schema(description = "Текстова назва HTTP-статусу", example = "Not Found")
        String error,

        @Schema(description = "Детальний опис причини виникнення помилки", example = "Чергу не знайдено")
        String message,

        @Schema(description = "Дата та час фіксації помилки", example = "2026-12-04T21:15:30")
        LocalDateTime timestamp
) { }