package com.example.bankcards.dto;

import com.example.bankcards.validation.ValidRole;

public record UserRoleUpdateRequest(
        @ValidRole
        String add,
        @ValidRole
        String remove) {
}
