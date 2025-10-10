package com.example.bankcards.service;

import com.example.bankcards.dto.CardResponse;
import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.CardStatus;
import com.example.bankcards.entity.User;
import com.example.bankcards.repository.CardRepository;
import com.example.bankcards.repository.UserRepository;
import com.example.bankcards.service.data.DataForCardServiceTest;
import com.example.bankcards.service.validator.CardValidator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CardServiceTest {

    @Mock
    private CardRepository cardRepository;
    @Mock
    private EncryptionService encryptionService;
    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private CardService cardService;

    private User user;
    private Card card;
    private Card card2;

    @BeforeEach
    void setUp() {
        user = DataForCardServiceTest.createUser();
        card = DataForCardServiceTest.createActiveCard(user);
        card2 = DataForCardServiceTest.createBlockedCard(user);
    }


    @Test
    void getCardByUser_ShouldReturnCardResponseForUser() {
        when(cardRepository.findByIdAndDeletedFalse(1L)).thenReturn(Optional.of(card));
        when(encryptionService.decrypt("1234123412341234")).thenReturn("************1234");

        CardResponse expected = new CardResponse(
                card.getId(),
                "************1234",
                card.getOwnerName(),
                YearMonth.of(card.getExpiryDate().getYear(), card.getExpiryDate().getMonth()),
                card.getStatus().toString(),
                card.getBalance()
        );
        try (MockedStatic<CardValidator> validatorMock = Mockito.mockStatic(CardValidator.class)) {
            validatorMock.when(() -> CardValidator.validateUserAccess(user, card)).thenAnswer(i -> null);

            CardResponse actual = cardService.getCardByUser(1L, user);

            assertNotNull(actual);
            assertEquals(expected.ownerName(), actual.ownerName());
            assertEquals(expected.cardStatus(), actual.cardStatus());
            assertEquals(expected.balance(), actual.balance());
            assertEquals(expected.encryptedNumber(), actual.encryptedNumber());

            verify(cardRepository).findByIdAndDeletedFalse(1L);
            validatorMock.verify(() -> CardValidator.validateUserAccess(user, card));
        }
    }

    @Test
    void getCardById_ShouldReturnCardResponseForUserID() {
        when(cardRepository.findByIdAndDeletedFalse(1L)).thenReturn(Optional.of(card));
        when(encryptionService.decrypt("1234123412341234")).thenReturn("************1234");

        CardResponse expected = new CardResponse(
                card.getId(),
                "************1234",
                card.getOwnerName(),
                YearMonth.of(card.getExpiryDate().getYear(), card.getExpiryDate().getMonth()),
                card.getStatus().toString(),
                card.getBalance()
        );

        CardResponse actual = cardService.getCardById(1L);

        assertNotNull(actual);
        assertEquals(expected.ownerName(), actual.ownerName());
        assertEquals(expected.cardStatus(), actual.cardStatus());
        assertEquals(expected.balance(), actual.balance());

        verify(cardRepository).findByIdAndDeletedFalse(1L);
    }

    @Test
    void requestBlockCard_ShouldSetBlockedCardStatus() {
        when(cardRepository.findByIdAndDeletedFalse(1L)).thenReturn(Optional.of(card));

        try (MockedStatic<CardValidator> validatorMock = Mockito.mockStatic(CardValidator.class)) {
            validatorMock.when(() -> CardValidator.validateUserAccess(user, card)).thenAnswer(i -> null);
            validatorMock.when(() -> CardValidator.validateCardStatus(card)).thenAnswer(i -> null);

            cardService.requestBlockCard(1L, user);

            assertEquals(CardStatus.BLOCKED, card.getStatus());

            verify(cardRepository).findByIdAndDeletedFalse(1L);
            validatorMock.verify(() -> CardValidator.validateUserAccess(user, card));
            validatorMock.verify(() -> CardValidator.validateCardStatus(card));
        }
    }

    @Test
    void getAllCardsForAdmin_shouldReturnCardsByUserAndStatus() {
        when(userRepository.findByIdAndDeletedFalse(1L)).thenReturn(Optional.of(user));
        when(encryptionService.decrypt("1234123412341234")).thenReturn("************1234");

        Page<Card> pagesWithCardActive = new PageImpl<>(List.of(card));

        when(cardRepository.findAllByOwnerAndStatus(eq(user), eq(CardStatus.ACTIVE), any(Pageable.class))).thenReturn(pagesWithCardActive);

        Page<CardResponse> actual = cardService.getAllCardsForAdmin(1L, "ACTIVE", 0, 10);

        assertNotNull(actual);
        assertEquals(1, actual.getTotalElements());
        assertEquals("************1234", actual.getContent().get(0).encryptedNumber());

        verify(userRepository).findByIdAndDeletedFalse(1L);
        verify(cardRepository).findAllByOwnerAndStatus(eq(user), eq(CardStatus.ACTIVE), any(Pageable.class));
        verify(encryptionService).decrypt("1234123412341234");
    }

    @Test
    void getAllCardsForAdmin_shouldReturnCardsByStatus() {
        when(encryptionService.decrypt("2222111122221111")).thenReturn("************1111");

        Page<Card> pagesWithCardBlocked = new PageImpl<>(List.of(card2));

        when(cardRepository.findAllByStatus(eq(CardStatus.BLOCKED), any(Pageable.class))).thenReturn(pagesWithCardBlocked);

        Page<CardResponse> actual = cardService.getAllCardsForAdmin(null, "BLOCKED", 0, 10);

        assertNotNull(actual);
        assertEquals(1, actual.getTotalElements());
        assertEquals("BLOCKED", actual.getContent().get(0).cardStatus());

        verify(cardRepository).findAllByStatus(eq(CardStatus.BLOCKED), any(Pageable.class));
        verify(encryptionService).decrypt("2222111122221111");
    }

    @Test
    void getAllCardsForAdmin_shouldReturnCardsByUser() {
        when(userRepository.findByIdAndDeletedFalse(1L)).thenReturn(Optional.of(user));
        when(encryptionService.decrypt("2222111122221111")).thenReturn("************1111");
        when(encryptionService.decrypt("1234123412341234")).thenReturn("************1234");

        Page<Card> pagesAll = new PageImpl<>(List.of(card, card2));

        when(cardRepository.findAllByOwner(eq(user), any(Pageable.class))).thenReturn(pagesAll);

        Page<CardResponse> actual = cardService.getAllCardsForAdmin(1L, "", 0, 10);

        assertNotNull(actual);
        assertEquals(2, actual.getTotalElements());
        assertEquals("ACTIVE", actual.getContent().get(0).cardStatus());
        assertEquals("BLOCKED", actual.getContent().get(1).cardStatus());

        verify(userRepository).findByIdAndDeletedFalse(1L);
        verify(cardRepository).findAllByOwner(eq(user), any(Pageable.class));
        verify(encryptionService).decrypt("2222111122221111");
        verify(encryptionService).decrypt("1234123412341234");
    }

    @Test
    void getAllCardsForAdmin_shouldReturnAllCards() {
        when(encryptionService.decrypt("2222111122221111")).thenReturn("************1111");
        when(encryptionService.decrypt("1234123412341234")).thenReturn("************1234");

        Page<Card> pagesAll = new PageImpl<>(List.of(card, card2));
        when(cardRepository.findAllByDeletedFalse(any(Pageable.class))).thenReturn(pagesAll);

        Page<CardResponse> actual = cardService.getAllCardsForAdmin(null, "", 0, 10);

        assertNotNull(actual);
        assertEquals(2, actual.getTotalElements());
        assertEquals("ACTIVE", actual.getContent().get(0).cardStatus());
        assertEquals("BLOCKED", actual.getContent().get(1).cardStatus());

        verify(cardRepository).findAllByDeletedFalse(any(Pageable.class));
        verify(encryptionService).decrypt("2222111122221111");
        verify(encryptionService).decrypt("1234123412341234");
    }


    @Test
    void getAllCardsForUsers_shouldReturnCardsByUserAndStatus() {
        when(encryptionService.decrypt("1234123412341234")).thenReturn("************1234");

        Page<Card> pagesWithCardActive = new PageImpl<>(List.of(card));

        when(cardRepository.findAllByOwnerAndStatus(eq(user), eq(CardStatus.ACTIVE), any(Pageable.class))).thenReturn(pagesWithCardActive);

        Page<CardResponse> actual = cardService.getAllCardsForUser(user, "ACTIVE", 0, 10);

        assertNotNull(actual);
        assertEquals(1, actual.getTotalElements());
        assertEquals("************1234", actual.getContent().get(0).encryptedNumber());
        assertEquals("ACTIVE", actual.getContent().get(0).cardStatus());

        verify(cardRepository).findAllByOwnerAndStatus(eq(user), eq(CardStatus.ACTIVE), any(Pageable.class));
        verify(encryptionService).decrypt("1234123412341234");
    }

    @Test
    void getAllCardsForUsers_shouldReturnCardsByUser() {
        when(encryptionService.decrypt("2222111122221111")).thenReturn("************1111");
        when(encryptionService.decrypt("1234123412341234")).thenReturn("************1234");

        Page<Card> pagesAll = new PageImpl<>(List.of(card, card2));

        when(cardRepository.findAllByOwner(eq(user), any(Pageable.class))).thenReturn(pagesAll);

        Page<CardResponse> actual = cardService.getAllCardsForUser(user, "", 0, 10);

        assertNotNull(actual);
        assertEquals(2, actual.getTotalElements());
        assertEquals("ACTIVE", actual.getContent().get(0).cardStatus());
        assertEquals("BLOCKED", actual.getContent().get(1).cardStatus());

        verify(cardRepository).findAllByOwner(eq(user), any(Pageable.class));
        verify(encryptionService).decrypt("2222111122221111");
        verify(encryptionService).decrypt("1234123412341234");
    }

    @Test
    void createCard_ShouldCreateCard() {
        when(userRepository.findByIdAndDeletedFalse(1L)).thenReturn(Optional.of(user));
        when(encryptionService.decrypt("1234123412341234")).thenReturn("************1234");
        when(encryptionService.encrypt(any(String.class))).thenReturn("1234123412341234");

        when(cardRepository.save(any(Card.class))).thenReturn(card);

        CardResponse actual = cardService.createCard(1L);

        assertNotNull(actual);
        assertEquals("ACTIVE", actual.cardStatus());
        assertEquals("************1234", actual.encryptedNumber());
        assertEquals(BigDecimal.ZERO, actual.balance());

        verify(encryptionService).encrypt(any(String.class));
        verify(encryptionService).decrypt("1234123412341234");
        verify(userRepository).findByIdAndDeletedFalse(1L);
        verify(cardRepository).save(any(Card.class));
    }

    @Test
    void blockCard_ShouldSetBlockedCardStatus() {
        when(cardRepository.findByIdAndDeletedFalse(1L)).thenReturn(Optional.of(card));

        try (MockedStatic<CardValidator> validatorMock = Mockito.mockStatic(CardValidator.class)) {
            validatorMock.when(() -> CardValidator.validateCardStatus(card)).thenAnswer(i -> null);

            cardService.blockCard(1L);

            assertEquals(CardStatus.BLOCKED, card.getStatus());

            verify(cardRepository).findByIdAndDeletedFalse(1L);
            validatorMock.verify(() -> CardValidator.validateCardStatus(card));
        }
    }

    @Test
    void activateCard_ShouldSetActiveCardStatus() {

        when(cardRepository.findByIdAndDeletedFalse(2L)).thenReturn(Optional.of(card2));

        try (MockedStatic<CardValidator> validatorMock = Mockito.mockStatic(CardValidator.class)) {
            validatorMock.when(() -> CardValidator.validateCardStatus(card2)).thenAnswer(i -> null);

            cardService.activateCard(2L);

            assertEquals(CardStatus.ACTIVE, card2.getStatus());

            verify(cardRepository).findByIdAndDeletedFalse(2L);
            validatorMock.verify(() -> CardValidator.validateCardStatus(card2));
        }
    }

    @Test
    void markToDeleteCard_ShouldSetDeletedCardStatusTrue() {
        when(cardRepository.findByIdAndDeletedFalse(1L)).thenReturn(Optional.of(card));
        cardService.markToDeleteCard(1L);

        assertTrue(card.isDeleted());
        verify(cardRepository).findByIdAndDeletedFalse(1L);
    }
}