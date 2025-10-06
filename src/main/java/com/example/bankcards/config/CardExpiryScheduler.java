package com.example.bankcards.config;

import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.CardStatus;
import com.example.bankcards.repository.CardRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Component
public class CardExpiryScheduler {

    private final CardRepository cardRepository;

    public CardExpiryScheduler(CardRepository cardRepository) {
        this.cardRepository = cardRepository;
    }

    @Transactional
    @Scheduled(cron = "0 0 0 * * ?")
    public void expireCards() {
        List<Card> cards = cardRepository.findAllByExpiryDateBeforeAndStatus(LocalDate.now(), CardStatus.ACTIVE);
        for (Card card : cards) {
            card.setStatus(CardStatus.EXPIRED);
        }
    }
}
