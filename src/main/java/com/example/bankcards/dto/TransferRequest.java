package com.example.bankcards.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record TransferRequest(
        @NotNull(message = "Отправитель не должен быть пустым")
        Long from,
        @NotNull(message = "Получатель не должен быть пустым")
        Long to,
        @DecimalMin(value = "0.01", message = "Сумма должна быть больше нуля")
        @Digits(integer = 10, fraction = 2, message = "Сумма должна иметь не более 2 знаков после запятой")
        @DecimalMax(value = "100000", message = "Сумма перевода не может превышать 100000")
        BigDecimal amount) {
}
