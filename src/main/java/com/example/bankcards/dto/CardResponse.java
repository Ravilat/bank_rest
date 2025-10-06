package com.example.bankcards.dto;

import java.math.BigDecimal;
import java.time.YearMonth;

public record CardResponse(Long id,
                           String encryptedNumber,
                           String ownerName,
                           YearMonth expiryDate,
                           String cardStatus,
                           BigDecimal balance) {
}
