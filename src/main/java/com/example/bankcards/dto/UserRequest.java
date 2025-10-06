package com.example.bankcards.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UserRequest(
        @NotBlank(message = "Логин не может быть null")
        String login,
        @NotBlank(message = "Имя не может быть null")
        String fullName,
        @NotBlank(message = "Пароль не может быть null")
        @Size(min = 8, max = 50, message = "Пароль должен быть от 8 до 50 символов")
        String password) {
}
