package com.example.bankcards.controller.data;

import com.example.bankcards.dto.CardResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;

public class CardControllerData {

    public static CardResponse card1 = new CardResponse(1L,
            "1234",
            "IVAN IVANOV",
            YearMonth.of(2025, 8),
            "ACTIVE",
            new BigDecimal("1000.01"));

    public static CardResponse card2 = new CardResponse(2L,
            "5678",
            "PETR PETROV",
            YearMonth.of(2023, 7),
            "ACTIVE",
            new BigDecimal("2000.02"));
    public static Page<CardResponse> pagesWithNullUser;
    public static Page<CardResponse> pagesWithUser1;

    static {
        pagesWithNullUser = new PageImpl<>(List.of(card1, card2));
        pagesWithUser1 = new PageImpl<>(List.of(card1));
    }

}
