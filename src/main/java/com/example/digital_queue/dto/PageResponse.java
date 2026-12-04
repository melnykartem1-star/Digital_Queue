package com.example.digital_queue.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

@Schema(description = "Обгортка для пагінованого списку елементів")
public record PageResponse<T>(
        @Schema(description = "Список елементів на поточній сторінці")
        List<T> content,

        @Schema(description = "Номер поточної сторінки", example = "0")
        int page,

        @Schema(description = "Максимальна кількість елементів на сторінці", example = "10")
        int size,

        @Schema(description = "Загальна кількість елементів за заданими фільтрами", example = "25")
        long totalElements,

        @Schema(description = "Загальна кількість сторінок", example = "3")
        int totalPages
) { }