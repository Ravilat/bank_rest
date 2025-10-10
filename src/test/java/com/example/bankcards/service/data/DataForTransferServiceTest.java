package com.example.bankcards.service.data;

import com.example.bankcards.entity.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

public class DataForTransferServiceTest {

    private User user1;
    private User user2;
    private Card card;
    private Card card2;
    private Card cardBlocked;
    private Card cardUser2;
    private Transfer transfer1;

    public static User getUser1() {
        User user = new User();
        user.setId(1L);
        user.setLogin("admin");
        user.setPassword("Admin-123456");
        user.setFullName("Ivan Ivanov");
        user.setRoles(new HashSet<>(Set.of(Role.ADMIN)));
        user.setDeleted(false);
        return user;
    }

    public static User getUser2() {
        User user = new User();
        user.setId(2L);
        user.setLogin("user");
        user.setPassword("User-123456");
        user.setFullName("Petr Petrov");
        user.setRoles(new HashSet<>(Set.of(Role.USER)));
        user.setDeleted(false);
        return user;
    }

    public static Card getCard(User user) {
        Card card = new Card();
        card.setId(1L);
        card.setEncryptedNumber("1234123412341234");
        card.setOwnerName("IVAN IVANOV");
        card.setOwner(user);
        card.setExpiryDate(LocalDate.of(2026, 1, 1));
        card.setStatus(CardStatus.ACTIVE);
        card.setBalance(BigDecimal.valueOf(100));
        card.setDeleted(false);
        return card;
    }

    public static Card getCard2(User user) {
        Card card = new Card();
        card.setId(2L);
        card.setEncryptedNumber("2222111122221111");
        card.setOwnerName("IVAN IVANOV");
        card.setOwner(user);
        card.setExpiryDate(LocalDate.of(2027, 1, 1));
        card.setStatus(CardStatus.ACTIVE);
        card.setBalance(BigDecimal.valueOf(200));
        card.setDeleted(false);
        return card;
    }

    public static Card getCardBlocked(User user) {
        Card cardBlocked = new Card();
        cardBlocked.setId(3L);
        cardBlocked.setEncryptedNumber("3333333333333333");
        cardBlocked.setOwnerName("IVAN IVANOV");
        cardBlocked.setOwner(user);
        cardBlocked.setExpiryDate(LocalDate.of(2027, 1, 1));
        cardBlocked.setStatus(CardStatus.BLOCKED);
        cardBlocked.setBalance(BigDecimal.valueOf(200));
        cardBlocked.setDeleted(false);
        return cardBlocked;
    }

    public static Card getCardUser2(User user) {
        Card cardUser2 = new Card();
        cardUser2.setId(4L);
        cardUser2.setEncryptedNumber("1011123412341234");
        cardUser2.setOwnerName("PETR PETROV");
        cardUser2.setOwner(user);
        cardUser2.setExpiryDate(LocalDate.of(2027, 1, 1));
        cardUser2.setStatus(CardStatus.ACTIVE);
        cardUser2.setBalance(BigDecimal.valueOf(200));
        cardUser2.setDeleted(false);
        return cardUser2;
    }

    public static Transfer getTransfer1(Card card, Card card2) {
        Transfer transfer1 = new Transfer();
        transfer1.setId(1L);
        transfer1.setFrom(card);
        transfer1.setTo(card2);
        transfer1.setAmount(BigDecimal.valueOf(10));
        return transfer1;
    }


}
