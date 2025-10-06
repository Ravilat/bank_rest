package com.example.bankcards.service.validator;

import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.CardStatus;
import com.example.bankcards.entity.Role;
import com.example.bankcards.entity.User;
import com.example.bankcards.exception.CardBlockedException;
import com.example.bankcards.exception.CardExpiredException;
import com.example.bankcards.exception.CustomAccessDeniedException;

import java.time.LocalDate;

public final class CardValidator {

    private CardValidator() {

    }

    public static void validateCardStatus(Card card) {
        if (card.getExpiryDate().isBefore(LocalDate.now()) && card.getStatus() == CardStatus.ACTIVE) {
            throw new CardExpiredException("Card has expired");
        }
        if (card.getStatus() == CardStatus.EXPIRED) {
            throw new CardExpiredException("Card has expired");
        }
        if (card.getStatus() == CardStatus.BLOCKED) {
            throw new CardBlockedException("Card has blocked");
        }
    }

    public static void validateUserAccess(User user, Card card) {
        if (!card.getOwner().equals(user) && !user.hasRole(Role.ADMIN)) {
            throw new CustomAccessDeniedException("User not owner this card");
        }
    }

}
