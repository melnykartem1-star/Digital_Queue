package com.example.digital_queue.controller;

import com.example.digital_queue.dto.*;
import com.example.digital_queue.dto.queue.QueuePatchRequest;
import com.example.digital_queue.dto.queue.QueueRequest;
import com.example.digital_queue.dto.queue.QueueResponse;
import com.example.digital_queue.dto.queue_place.BatchJoinRequest;
import com.example.digital_queue.dto.queue_place.QueuePlaceRequest;
import com.example.digital_queue.dto.queue_place.QueuePlaceResponse;
import com.example.digital_queue.service.QueuePlaceService;
import com.example.digital_queue.service.QueueService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/queues")
@Tag(name = "Електронні черги", description = "Операції управління електронними чергами, фільтрації, пагінації, часткового оновлення та обслуговування учасників")
public class QueueController {

    private final QueueService queueService;
    private final QueuePlaceService queuePlaceService;

    public QueueController(QueueService queueService, QueuePlaceService queuePlaceService) {
        this.queueService = queueService;
        this.queuePlaceService = queuePlaceService;
    }

    @Operation(
            summary = "Отримання списку активних черг з фільтрацією та пагінацією",
            description = "Повертає пагінований перелік активних електронних черг із підтримкою пошуку за назвою, фільтрації за власником і статусом закриття, а також сортування за обраним полем"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Сторінку електронних черг успішно отримано"),
            @ApiResponse(responseCode = "400", description = "Некоректні параметри пагінації або сортування (наприклад, page < 0, size > 100 або невідоме поле sortBy)",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    })
    @GetMapping
    public ResponseEntity<PageResponse<QueueResponse>> getQueues(
            @Parameter(description = "Фільтр за підрядком у назві черги", example = "ЦНАП")
            @RequestParam(required = false) String title,

            @Parameter(description = "Фільтр за ідентифікатором власника черги", example = "1")
            @RequestParam(required = false) Long ownerId,

            @Parameter(description = "Фільтр за статусом черги", example = "false")
            @RequestParam(required = false) Boolean isClosed,

            @Parameter(description = "Номер сторінки результатів", example = "0")
            @RequestParam(defaultValue = "0") int page,

            @Parameter(description = "Кількість записів на одній сторінці", example = "10")
            @RequestParam(defaultValue = "10") int size,

            @Parameter(description = "Поле для сортування результатів (доступні: id, title)", example = "id")
            @RequestParam(defaultValue = "id") String sortBy,

            @Parameter(description = "Напрямок сортування", example = "asc")
            @RequestParam(defaultValue = "asc") String direction
    ) {
        PageResponse<QueueResponse> response = queueService.getAllActiveQueues(
                title, ownerId, isClosed, page, size, sortBy, direction
        );
        return ResponseEntity.ok(response);
    }

    @Operation(
            summary = "Отримання детальної інформації про чергу",
            description = "Повертає метадані електронної черги за її ідентифікатором, включаючи ім'я власника, статус прийому та поточну кількість учасників"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Інформацію про чергу успішно отримано"),
            @ApiResponse(responseCode = "400", description = "Некоректний формат ідентифікатора черги",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Чергу з вказаним ID не знайдено або її було видалено",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    })
    @GetMapping("/{id}")
    public ResponseEntity<QueueResponse> getQueueById(
            @Parameter(description = "Унікальний ідентифікатор черги", example = "1", required = true)
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(queueService.getQueueById(id));
    }

    @Operation(
            summary = "Створення нової електронної черги",
            description = "Створює нову відкриту електронну чергу від імені користувача, зазначеного у заголовку X-User-Id, який стає власником цієї черги"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Чергу успішно створено"),
            @ApiResponse(responseCode = "400", description = "Відсутній заголовок X-User-Id або некоректні дані запиту",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Користувача-власника із зазначеним X-User-Id не знайдено",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PostMapping
    public ResponseEntity<QueueResponse> createQueue(
            @Parameter(description = "Ідентифікатор користувача, який створює чергу", example = "1", required = true)
            @RequestHeader("X-User-Id") Long userId,
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Параметри нової черги",
                    required = true
            )
            @Valid @RequestBody QueueRequest queueRequest
    ) {
        QueueResponse created = queueService.createQueue(userId, queueRequest);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.id())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @Operation(
            summary = "Повне оновлення назви черги",
            description = "Оновлює назву існуючої електронної черги. Виконання операції дозволено виключно власнику цієї черги"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Назву черги успішно оновлено"),
            @ApiResponse(responseCode = "400", description = "Відсутній заголовок X-User-Id або порожня назва черги",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Користувач не є власником черги та не має прав на її зміну",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Користувача або чергу не знайдено",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PutMapping("/{id}")
    public ResponseEntity<QueueResponse> updateQueue(
            @Parameter(description = "Унікальний ідентифікатор черги", example = "1", required = true)
            @PathVariable Long id,
            @Parameter(description = "Ідентифікатор власника черги", example = "1", required = true)
            @RequestHeader("X-User-Id") Long userId,
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Оновлені дані черги",
                    required = true
            )
            @Valid @RequestBody QueueRequest queueRequest
    ) {
        return ResponseEntity.ok(queueService.updateQueue(userId, id, queueRequest));
    }

    @Operation(
            summary = "Часткове оновлення черги (RFC 6902 та RFC 7386)",
            description = "Виконує часткове оновлення полів title та isClosed електронної черги. Підтримує два стандарти залежно від заголовка Content-Type: " +
                    "JSON Patch (RFC 6902, application/json-patch+json) та JSON Merge Patch (RFC 7386, application/merge-patch+json). Доступно лише власнику черги"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Чергу успішно частково оновлено"),
            @ApiResponse(responseCode = "400", description = "Некоректний синтаксис патчу, спроба змінити заборонене поле або порушення правил валідації",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Користувач не є власником черги",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Користувача або чергу не знайдено",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "415", description = "Непідтримуваний заголовок Content-Type (очікується application/json-patch+json або application/merge-patch+json)",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PatchMapping(value = "/{id}", consumes = "application/json-patch+json")
    public ResponseEntity<QueueResponse> patchQueueJsonPatch(
            @Parameter(description = "Унікальний ідентифікатор черги", example = "1", required = true)
            @PathVariable Long id,
            @Parameter(description = "Ідентифікатор власника черги", example = "1", required = true)
            @RequestHeader("X-User-Id") Long userId,
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Масив інструкцій JSON Patch згідно зі стандартом RFC 6902",
                    required = true,
                    content = @Content(
                            mediaType = "application/json-patch+json",
                            schema = @Schema(implementation = String.class),
                            examples = @ExampleObject(
                                    name = "JSON Patch приклад",
                                    value = "[{\"op\": \"replace\", \"path\": \"/title\", \"value\": \"Оновлена черга\"}]"
                            )
                    )
            )
            @RequestBody String patchBody
    ) {
        return ResponseEntity.ok(queueService.patchQueueWithJsonPatch(userId, id, patchBody));
    }

    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Чергу успішно частково оновлено"),
            @ApiResponse(responseCode = "400", description = "Некоректний синтаксис патчу або порушення правил валідації",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Користувач не є власником черги",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Користувача або чергу не знайдено",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "415", description = "Непідтримуваний заголовок Content-Type",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    })
    @Operation(
            summary = "Часткове оновлення черги (RFC 7386 — JSON Merge Patch)",
            description = "Виконує часткове оновлення полів title та isClosed електронної черги шляхом злиття переданого JSON-об'єкта з поточним станом ресурсу (RFC 7386). Доступно лише власнику черги"
    )
    @PatchMapping(value = "/{id}", consumes = "application/merge-patch+json")
    public ResponseEntity<QueueResponse> patchQueueMergePatch(
            @Parameter(description = "Унікальний ідентифікатор черги", example = "1", required = true)
            @PathVariable Long id,
            @Parameter(description = "Ідентифікатор власника черги", example = "1", required = true)
            @RequestHeader("X-User-Id") Long userId,
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "JSON-об'єкт зі змінюваними полями згідно зі стандартом RFC 7386",
                    required = true,
                    content = @Content(
                            mediaType = "application/merge-patch+json",
                            schema = @Schema(implementation = QueuePatchRequest.class),
                            examples = @ExampleObject(
                                    name = "JSON Merge Patch приклад",
                                    value = "{\"isClosed\": true}"
                            )
                    )
            )
            @RequestBody String patchBody
    ) {
        return ResponseEntity.ok(queueService.patchQueueWithMergePatch(userId, id, patchBody));
    }

    @Operation(
            summary = "Закриття запису в чергу",
            description = "Встановлює статус черги як закритий, забороняючи реєстрацію нових учасників, але зберігаючи поточну чергу для обслуговування. Доступно лише власнику черги"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Запис у чергу успішно закрито"),
            @ApiResponse(responseCode = "400", description = "Відсутній або некоректний заголовок X-User-Id",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Користувач не є власником черги",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Користувача або чергу не знайдено",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PostMapping("/{id}/close")
    public ResponseEntity<Void> closeQueue(
            @Parameter(description = "Унікальний ідентифікатор черги", example = "1", required = true)
            @PathVariable Long id,
            @Parameter(description = "Ідентифікатор власника черги", example = "1", required = true)
            @RequestHeader("X-User-Id") Long userId
    ) {
        queueService.closeQueue(userId, id);
        return ResponseEntity.noContent().build();
    }

    @Operation(
            summary = "Видалення електронної черги",
            description = "Виконує транзакційне м'яке видалення електронної черги за її ідентифікатором із видаленням усіх активних талонів учасників. Операція дозволена виключно власнику черги"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Чергу успішно видалено"),
            @ApiResponse(responseCode = "400", description = "Відсутній або некоректний заголовок X-User-Id",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Користувач не є власником черги",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Користувача або чергу не знайдено",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteQueue(
            @Parameter(description = "Унікальний ідентифікатор черги", example = "1", required = true)
            @PathVariable Long id,
            @Parameter(description = "Ідентифікатор власника черги", example = "1", required = true)
            @RequestHeader("X-User-Id") Long userId
    ) {
        queueService.deleteQueueById(userId, id);
        return ResponseEntity.noContent().build();
    }

    @Operation(
            summary = "Отримання списку учасників черги",
            description = "Повертає відсортований за номером талона список усіх активних учасників черги з розрахованим показником кількості людей попереду"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Список учасників черги успішно отримано"),
            @ApiResponse(responseCode = "400", description = "Некоректний формат ідентифікатора черги",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Чергу з вказаним ID не знайдено",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    })
    @GetMapping("/{id}/places")
    public ResponseEntity<List<QueuePlaceResponse>> getQueueParticipants(
            @Parameter(description = "Унікальний ідентифікатор черги", example = "1", required = true)
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(queuePlaceService.getAllByQueueId(id));
    }

    @Operation(
            summary = "Запис користувача в електронну чергу",
            description = "Реєструє користувача у відкриту чергу, генерує незмінний номер талона та повертає інформацію про місце в черзі"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Користувач успішно зайняв місце в черзі"),
            @ApiResponse(responseCode = "400", description = "Відсутній або некоректний заголовок X-User-Id",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Користувача або чергу не знайдено",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "Запис у цю чергу закрито або користувач уже стоїть у цій черзі",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PostMapping("/{id}/places")
    public ResponseEntity<QueuePlaceResponse> joinQueue(
            @Parameter(description = "Унікальний ідентифікатор черги", example = "1", required = true)
            @PathVariable Long id,
            @Parameter(description = "Ідентифікатор користувача, який стає в чергу", example = "2", required = true)
            @RequestHeader("X-User-Id") Long userId
    ) {
        QueuePlaceResponse created = queuePlaceService.joinQueue(new QueuePlaceRequest(userId, id));
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{placeId}")
                .buildAndExpand(created.id())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @Operation(
            summary = "Груповий запис користувачів у чергу",
            description = "Реєструє список користувачів у відкриту чергу в межах єдиної транзакції БД. Якщо хоча б один користувач не існує або вже стоїть у черзі, виконується повний відкат усіх змін"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Усіх користувачів зі списку успішно додано в чергу"),
            @ApiResponse(responseCode = "400", description = "Порожній або некоректний список ID користувачів",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Чергу або одного з користувачів не знайдено - транзакцію скасовано",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "Чергу закрито або один із користувачів уже стоїть у черзі - транзакцію скасовано",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PostMapping("/{id}/places/batch")
    public ResponseEntity<List<QueuePlaceResponse>> joinQueueBatch(
            @Parameter(description = "Унікальний ідентифікатор черги", example = "1", required = true)
            @PathVariable Long id,
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Список ID користувачів для групового додавання в чергу",
                    required = true,
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = BatchJoinRequest.class),
                            examples = {
                                    @ExampleObject(
                                            name = "Успішний запис",
                                            value = "{\"userIds\": [5, 6]}"
                                    ),
                                    @ExampleObject(
                                            name = "Помилка з відкатом",
                                            value = "{\"userIds\": [7, 999]}"
                                    )
                            }
                    )
            )
            @Valid @RequestBody BatchJoinRequest request
    ) {
        List<QueuePlaceResponse> created = queuePlaceService.joinQueueBatch(id, request.userIds());
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @Operation(
            summary = "Виклик наступного учасника черги",
            description = "Знаходить учасника з найменшим номером талона, вилучає його з черги та повертає дані викликаного користувача. Операція доступна лише власнику черги"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Наступного учасника успішно викликано"),
            @ApiResponse(responseCode = "400", description = "Відсутній або некоректний заголовок X-User-Id",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Користувач не є власником черги",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Користувача або чергу не знайдено, або черга наразі порожня",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PostMapping("/{id}/places/next")
    public ResponseEntity<QueuePlaceResponse> callNext(
            @Parameter(description = "Унікальний ідентифікатор черги", example = "1", required = true)
            @PathVariable Long id,
            @Parameter(description = "Ідентифікатор власника черги", example = "1", required = true)
            @RequestHeader("X-User-Id") Long userId
    ) {
        return ResponseEntity.ok(queuePlaceService.callNext(userId, id));
    }

    @Operation(
            summary = "Видалення учасника або вихід із черги",
            description = "Видаляє запис про місце в черзі. Виконати операцію може або сам учасник, або власник черги. Номери талонів інших учасників при цьому не змінюються"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Учасника успішно видалено з черги"),
            @ApiResponse(responseCode = "400", description = "Відсутній заголовок X-User-Id або некоректний формат ідентифікаторів",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Недостатньо прав - користувач не є ані власником черги, ані власником цього талона",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Користувача, чергу або вказане місце в черзі не знайдено",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    })
    @DeleteMapping("/{queueId}/places/{placeId}")
    public ResponseEntity<Void> removeParticipant(
            @Parameter(description = "Унікальний ідентифікатор черги", example = "1", required = true)
            @PathVariable Long queueId,
            @Parameter(description = "Унікальний ідентифікатор місця в черзі", example = "10", required = true)
            @PathVariable Long placeId,
            @Parameter(description = "Ідентифікатор користувача, який ініціює видалення", example = "2", required = true)
            @RequestHeader("X-User-Id") Long userId
    ) {
        queuePlaceService.removeFromQueue(userId, queueId, placeId);
        return ResponseEntity.noContent().build();
    }
}