package com.example.bankcards.controller;

import com.example.bankcards.dto.UserRequest;
import com.example.bankcards.dto.UserResponse;
import com.example.bankcards.entity.User;
import com.example.bankcards.security.AuthUser;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.example.bankcards.service.UserService;

import java.util.stream.Collectors;
@Slf4j
@RestController
@RequestMapping("/api/user/me")
@Tag(name = "USERS", description = "API для пользователей с правами USER/ADMIN")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping()
    @Operation(summary = "Просмотр своего профиля")
    public ResponseEntity<UserResponse> getProfile() {
        log.debug("getProfile");
        User user = AuthUser.authUser();
        UserResponse userResponse = new UserResponse(
                user.getId(),
                user.getLogin(),
                user.getFullName(),
                user.getRoles().stream()
                        .map(Enum::toString)
                        .collect(Collectors.toSet()),
                user.getRegistrationDate()
        );
        return ResponseEntity.ok(userResponse);
    }

    @PatchMapping()
    @Operation(summary = "Изменение данных в профиле", description = "Можно поменять: логин, пароль, полное имя")
    public ResponseEntity<UserResponse> updateUser(@Valid @RequestBody UserRequest userRequest) {
        User user = AuthUser.authUser();
        UserResponse userResponse = userService.updateProfile(user, userRequest);
        return ResponseEntity.ok(userResponse);
    }

}
