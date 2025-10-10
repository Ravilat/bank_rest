package com.example.bankcards.controller.data;

import com.example.bankcards.dto.UserResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

public class AdminUserControllerData {

    public static final UserResponse user1 = new UserResponse(1L,
            "Ivanov",
            "Ivanov Ivan",
            Set.of("ADMIN"),
            LocalDateTime.of(2020, 10, 5, 12, 20));
    public static final UserResponse user2 = new UserResponse(1L,
            "Petrov",
            "Petrov Petr",
            Set.of("USER"),
            LocalDateTime.of(2021, 11, 6, 13, 30));

    public static Page<UserResponse> pagesWithNullRole;
    public static Page<UserResponse> pagesWithUser1;

    static {
        pagesWithNullRole = new PageImpl<>(List.of(user1, user2));
        pagesWithUser1 = new PageImpl<>(List.of(user1));
    }
}
