package com.example.bankcards.dto;

import java.time.LocalDateTime;
import java.util.Set;

public record UserResponse(Long id,
                           String login,
                           String fullName,
                           Set<String> roles,
                           LocalDateTime registrationDate) {
}
