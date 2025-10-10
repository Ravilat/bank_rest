package com.example.bankcards.controller;

import com.example.bankcards.dto.UserRequest;
import com.example.bankcards.dto.UserResponse;
import com.example.bankcards.dto.UserRoleUpdateRequest;
import com.example.bankcards.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/users")
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "ADMIN USERS", description = "Управление пользователями с правами администратора")
public class AdminUserController {

    private final UserService userService;

    public AdminUserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/all")
    @Operation(summary = "Получение всех пользователей", description = "Сортировка по имени пользователя," +
            "возможна фильтрация по ролям")
    public ResponseEntity<Page<UserResponse>> getAllUsers(
            @Parameter(description = "Роль пользователя (ADMIN, USER) для сортировки (опционально)")
            @RequestParam(required = false) String role,
            @Parameter(description = "Номер страницы (начиная с 0)")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Количество записей на странице")
            @RequestParam(defaultValue = "20") int size) {
        Page<UserResponse> users = userService.getAllUsers(role, page, size);
        return ResponseEntity.ok(users);
    }


    @GetMapping("/{id}")
    @Operation(summary = "Получение пользователя по ID")
    public ResponseEntity<UserResponse> getUser(
            @Parameter(description = "ID пользователя")
            @PathVariable Long id) {
        return ResponseEntity.ok(userService.getUserById(id));
    }


    @PostMapping()
    @Operation(summary = "Создание пользователя", description = "Для создания пользователя нужен логин (уникальный)," +
            " полное имя и пароль. Роль нового пользователя: USER." +
            " Пароль должен быть длиной от 8 до 50 символов, в пароле должны быть минимум" +
            " одна прописная буква, одна строчная буква и одна цифра.")
    public ResponseEntity<UserResponse> createUser(
            @Valid @RequestBody UserRequest userRequest) {
        return ResponseEntity.ok(userService.createUser(userRequest));
    }

    @PatchMapping("/{id}/roles")
    @Operation(summary = "Обновление роли пользователя", description = "Можно удалить существующую или добавить новую роль")
    public ResponseEntity<UserResponse> updateRole(
            @Parameter(description = "ID пользователя для обновления роли")
            @PathVariable Long id,
            @Valid @RequestBody UserRoleUpdateRequest request) {
        return ResponseEntity.ok(userService.updateRole(id, request));
    }


    @DeleteMapping("/{id}")
    @Operation(summary = "Удаление пользователя", description = "Удаление пользователя по ID, " +
            "(не удаляет из базы, помечает как удаленного)")
    public ResponseEntity<Void> deleteUser(
            @Parameter(description = "ID пользователя для удаления")
            @PathVariable Long id) {
        userService.markToDelete(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/activate/{id}")
    @Operation(summary = "Восстановление пользователя",
            description = "Восстановление пользователя после удаления по ID")
    public ResponseEntity<Void> activateDeleteUser(
            @Parameter(description = "ID пользователя для восстановления")
            @PathVariable Long id) {
        userService.activateUser(id);
        return ResponseEntity.noContent().build();
    }

}
