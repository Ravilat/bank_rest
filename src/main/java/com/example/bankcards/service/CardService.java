package com.example.bankcards.service;

import com.example.bankcards.dto.CardResponse;
import com.example.bankcards.entity.*;
import com.example.bankcards.exception.*;
import com.example.bankcards.repository.CardRepository;
import com.example.bankcards.repository.UserRepository;
import com.example.bankcards.util.TransliterationUtil;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;

import static com.example.bankcards.service.validator.CardValidator.validateCardStatus;
import static com.example.bankcards.service.validator.CardValidator.validateUserAccess;
import static com.example.bankcards.util.CardUtil.*;

@Service
@Transactional
public class CardService {

    private final CardRepository cardRepository;
    private final EncryptionService encryptionService;
    private final UserRepository userRepository;

    public CardService(CardRepository cardRepository,
                       EncryptionService encryptionService,
                       UserRepository userRepository) {
        this.cardRepository = cardRepository;
        this.encryptionService = encryptionService;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public CardResponse getCardByUser(Long cardId, User user) {
        Card card = cardRepository.findByIdAndDeletedFalse(cardId)
                .orElseThrow(() -> new CardNotFoundException(cardId));
        validateUserAccess(user, card);
        return mapToResponse(card);
    }

    @Transactional(readOnly = true)
    public CardResponse getCardById(Long cardId) {
        Card card = cardRepository.findByIdAndDeletedFalse(cardId)
                .orElseThrow(() -> new CardNotFoundException(cardId));
        return mapToResponse(card);
    }

    public void requestBlockCard(Long cardId, User user) {
        Card card = cardRepository.findByIdAndDeletedFalse(cardId)
                .orElseThrow(() -> new CardNotFoundException(cardId));
        validateUserAccess(user, card);
        validateCardStatus(card);
        card.setStatus(CardStatus.BLOCKED);
    }

    @Transactional(readOnly = true)
    public Page<CardResponse> getAllCardsForAdmin(Long userId, String status, int page, int size) {

        CardStatus statusEnum;
        Pageable pageable = PageRequest.of(page, size, Sort.by("owner.fullName").ascending());
        Page<Card> cards;

        if (status != null && !status.isEmpty()) {
            try {
                statusEnum = CardStatus.valueOf(status.toUpperCase());
            } catch (IllegalArgumentException e) {
                throw new IllegalArgumentException("Uncorrected status card: " + status);
            }
            if (userId != null && userId > 0) {
                User user = userRepository.findByIdAndDeletedFalse(userId)
                        .orElseThrow(() -> new UsernameNotFoundException("User not found"));
                cards = cardRepository.findAllByOwnerAndStatus(user, statusEnum, pageable);
            } else {
                cards = cardRepository.findAllByStatus(statusEnum, pageable);
            }
        } else {
            if (userId != null && userId > 0) {
                User user = userRepository.findByIdAndDeletedFalse(userId)
                        .orElseThrow(() -> new UsernameNotFoundException("User not found"));
                cards = cardRepository.findAllByOwner(user, pageable);
            } else {
                cards = cardRepository.findAllByDeletedFalse(pageable);
            }
        }
        return cards.map(this::mapToResponse);
    }

    @Transactional(readOnly = true)
    public Page<CardResponse> getAllCardsForUser(User user, String status, int page, int size) {

        CardStatus statusEnum;
        Pageable pageable = PageRequest.of(page, size, Sort.by("owner.fullName").ascending());
        Page<Card> cards;

        if (status != null && !status.isEmpty()) {
            try {
                statusEnum = CardStatus.valueOf(status.toUpperCase());
            } catch (IllegalArgumentException e) {
                throw new IllegalArgumentException("Uncorrected status card: " + status);
            }
            cards = cardRepository.findAllByOwnerAndStatus(user, statusEnum, pageable);
        } else {
            cards = cardRepository.findAllByOwner(user, pageable);
        }
        return cards.map(this::mapToResponse);
    }

    public CardResponse createCard(Long userId) {
        User user = userRepository.findByIdAndDeletedFalse(userId)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));
        String encryptedNumber = encryptionService.encrypt(generateCardNumber());
        Card card = getCard(encryptedNumber, user);
        boolean saved = false;
        while (!saved) {
            try {
                cardRepository.save(card);
                saved = true;
            } catch (DataIntegrityViolationException e) {
                encryptedNumber = encryptionService.encrypt(generateCardNumber());
                card = getCard(encryptedNumber, user);
            }
        }
        return mapToResponse(card);
    }

    public void blockCard(Long cardId) {
        Card card = cardRepository.findByIdAndDeletedFalse(cardId)
                .orElseThrow(() -> new CardNotFoundException(cardId));
        validateCardStatus(card);
        card.setStatus(CardStatus.BLOCKED);
    }

    public void activateCard(Long cardId) {
        Card card = cardRepository.findByIdAndDeletedFalse(cardId)
                .orElseThrow(() -> new CardNotFoundException(cardId));
        validateCardStatus(card);
        card.setStatus(CardStatus.ACTIVE);
    }

    public void markToDeleteCard(Long cardId) {
        Card card = cardRepository.findByIdAndDeletedFalse(cardId)
                .orElseThrow(() -> new CardNotFoundException(cardId));
        card.setDeleted(true);
    }

    private static Card getCard(String encryptedNumber, User user) {
        Card card = new Card();
        card.setEncryptedNumber(encryptedNumber);
        card.setOwner(user);
        String ownerName = TransliterationUtil.translit(user.getFullName());
        card.setOwnerName(ownerName);
        card.setExpiryDate(LocalDate.now().plusYears(5));
        card.setStatus(CardStatus.ACTIVE);
        card.setBalance(BigDecimal.ZERO);
        card.setDeleted(false);
        return card;
    }

    private CardResponse mapToResponse(Card card) {
        return new CardResponse(
                card.getId(),
                getMaskNumber(encryptionService.decrypt(card.getEncryptedNumber())),
                card.getOwnerName(),
                YearMonth.of(card.getExpiryDate().getYear(), card.getExpiryDate().getMonth()),
                card.getStatus().name(),
                card.getBalance()
        );
    }
}
