package com.example.digital_queue.controller;

import com.example.digital_queue.dto.ErrorResponse;
import com.example.digital_queue.dto.user.UserRequest;
import com.example.digital_queue.dto.user.UserResponse;
import com.example.digital_queue.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/users")
@Tag(name = "Користувачі", description = "CRUD-операції для управління профілями користувачів системи")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @Operation(
            summary = "Отримання списку активних користувачів з пошуком за ім'ям",
            description = "Повертає перелік активних користувачів системи. Якщо передано параметр name, виконує регістронезалежний пошук за підрядком імені в БД"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Список активних користувачів успішно отримано")
    })
    @GetMapping
    public ResponseEntity<List<UserResponse>> getAllUsers(
            @Parameter(description = "Фільтр за підрядком в імені користувача", example = "Артем")
            @RequestParam(required = false) String name
    ) {
        return ResponseEntity.ok(userService.searchUsersByName(name));
    }

    @Operation(
            summary = "Отримання користувача за ідентифікатором",
            description = "Шукає та повертає дані активного користувача за його унікальним числовим ідентифікатором"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Користувача знайдено"),
            @ApiResponse(responseCode = "400", description = "Некоректний формат ідентифікатора користувача",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Користувача з вказаним ID не знайдено або його було видалено",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    })
    @GetMapping("/{id}")
    public ResponseEntity<UserResponse> getUserById(
            @Parameter(description = "Унікальний ідентифікатор користувача", example = "1", required = true)
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(userService.getUserById(id));
    }

    @Operation(
            summary = "Створення нового користувача",
            description = "Реєструє нового користувача в системі за переданим ім'ям, генерує унікальний ID у БД та повертає створений профіль разом із заголовком Location"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Користувача успішно створено"),
            @ApiResponse(responseCode = "400", description = "Некоректне тіло запиту або порожнє ім'я користувача",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PostMapping
    public ResponseEntity<UserResponse> createUser(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Дані для створення нового користувача",
                    required = true
            )
            @Valid @RequestBody UserRequest userRequest
    ) {
        UserResponse created = userService.createUser(userRequest);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.id())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @Operation(
            summary = "Повне оновлення даних користувача",
            description = "Оновлює ім'я існуючого активного користувача за його унікальним ідентифікатором"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Дані користувача успішно оновлено"),
            @ApiResponse(responseCode = "400", description = "Некоректний формат ID або порожнє ім'я користувача",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Користувача з вказаним ID не знайдено",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PutMapping("/{id}")
    public ResponseEntity<UserResponse> updateUser(
            @Parameter(description = "Унікальний ідентифікатор користувача", example = "1", required = true)
            @PathVariable Long id,
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Оновлені дані користувача",
                    required = true
            )
            @Valid @RequestBody UserRequest userRequest
    ) {
        return ResponseEntity.ok(userService.updateUser(id, userRequest));
    }

    @Operation(
            summary = "Видалення користувача",
            description = "Виконує транзакційне м'яке видалення користувача за його ідентифікатором, прибираючи його з усіх черг та деактивуючи обліковий запис у БД"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Користувача успішно видалено"),
            @ApiResponse(responseCode = "400", description = "Некоректний формат ідентифікатора користувача",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Користувача з вказаним ID не знайдено",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(
            @Parameter(description = "Унікальний ідентифікатор користувача", example = "1", required = true)
            @PathVariable Long id
    ) {
        userService.deleteUserById(id);
        return ResponseEntity.noContent().build();
    }
}