package com.example.bankcards.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record LoginRequest(
        @NotBlank(message = "Логин не может быть null")
        String login,
        @NotBlank(message = "Пароль не может быть null")
        @Size(min = 8, max = 50, message = "Пароль должен быть от 8 до 50 символов")
        String password) {
}
