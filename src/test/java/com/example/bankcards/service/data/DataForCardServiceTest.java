package com.example.bankcards.service.data;

import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.CardStatus;
import com.example.bankcards.entity.Role;
import com.example.bankcards.entity.User;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Set;

public class DataForCardServiceTest {


    public static User createUser() {
        User user = new User();
        user.setId(1L);
        user.setLogin("admin");
        user.setPassword("Admin-123456");
        user.setFullName("Ivan Ivanov");
        user.setRoles(Set.of(Role.ADMIN));
        user.setDeleted(false);
        return user;
    }

    public static Card createActiveCard(User owner) {
        Card card = new Card();
        card.setId(1L);
        card.setEncryptedNumber("1234123412341234");
        card.setOwnerName("IVAN IVANOV");
        card.setOwner(owner);
        card.setExpiryDate(LocalDate.of(2026, 1, 1));
        card.setStatus(CardStatus.ACTIVE);
        card.setBalance(BigDecimal.valueOf(100));
        card.setDeleted(false);
        return card;
    }

    public static Card createBlockedCard(User owner) {

        Card card = new Card();
        card.setId(2L);
        card.setEncryptedNumber("2222111122221111");
        card.setOwnerName("IVAN IVANOV");
        card.setOwner(owner);
        card.setExpiryDate(LocalDate.of(2027, 1, 1));
        card.setStatus(CardStatus.BLOCKED);
        card.setBalance(BigDecimal.valueOf(200));
        card.setDeleted(false);
        return card;
    }
}
