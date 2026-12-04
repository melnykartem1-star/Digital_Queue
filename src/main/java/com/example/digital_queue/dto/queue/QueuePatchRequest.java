package com.example.digital_queue.dto.queue;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Schema(description = "Модель полів черги, доступних для часткового оновлення")
public class QueuePatchRequest {

    @Schema(description = "Нова назва черги", example = "Оновлена черга в ЦНАП")
    @NotBlank(message = "Назва черги не може бути порожнім")
    private String title;

    @Schema(description = "Прапорець закриття запису в чергу", example = "true")
    @NotNull(message = "Статус закриття черги не може бути null")
    private Boolean isClosed;

    public QueuePatchRequest() {}

    public QueuePatchRequest(String title, Boolean isClosed) {
        this.title = title;
        this.isClosed = isClosed;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public Boolean getIsClosed() {
        return isClosed;
    }

    public void setIsClosed(Boolean isClosed) {
        this.isClosed = isClosed;
    }
}