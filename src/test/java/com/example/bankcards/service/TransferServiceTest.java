package com.example.bankcards.service;

import com.example.bankcards.dto.TransferRequest;
import com.example.bankcards.dto.TransferResponse;
import com.example.bankcards.entity.*;
import com.example.bankcards.exception.CardBlockedException;
import com.example.bankcards.exception.InsufficientFundsException;
import com.example.bankcards.repository.CardRepository;
import com.example.bankcards.repository.TransferRepository;
import com.example.bankcards.repository.UserRepository;
import com.example.bankcards.service.data.DataForTransferServiceTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransferServiceTest {
    @Mock
    private CardRepository cardRepository;
    @Mock
    private TransferRepository transferRepository;
    @Mock
    private UserRepository userRepository;
    @InjectMocks
    private TransferService transferService;

    private User user1;
    private User user2;
    private Card card;
    private Card card2;
    private Card cardBlocked;
    private Card cardUser2;
    private Transfer transfer;

    @BeforeEach
    void setUp() {

        user1 = DataForTransferServiceTest.getUser1();
        user2 = DataForTransferServiceTest.getUser2();
        card = DataForTransferServiceTest.getCard(user1);
        card2 = DataForTransferServiceTest.getCard2(user1);
        cardBlocked = DataForTransferServiceTest.getCardBlocked(user1);
        cardUser2 = DataForTransferServiceTest.getCardUser2(user2);
        transfer = DataForTransferServiceTest.getTransfer1(card, card2);

    }

    @Test
    void transfer_ShouldTransferSuccess() {
        when(cardRepository.findByIdAndDeletedFalse(1L)).thenReturn(Optional.of(card));
        when(cardRepository.findByIdAndDeletedFalse(2L)).thenReturn(Optional.of(card2));
        when(transferRepository.save(any(Transfer.class))).thenReturn(null);

        TransferRequest transferRequest = new TransferRequest(2L, 1L, BigDecimal.valueOf(100));

        TransferResponse actual = transferService.transfer(user1, transferRequest);
        assertNotNull(actual);
        assertEquals(BigDecimal.valueOf(100), actual.amount());
        assertEquals(1L, actual.to());
        assertEquals(2L, actual.from());
        assertEquals(BigDecimal.valueOf(100), card2.getBalance());
        assertEquals(BigDecimal.valueOf(200), card.getBalance());

        verify(cardRepository).findByIdAndDeletedFalse(1L);
        verify(cardRepository).findByIdAndDeletedFalse(2L);
        verify(transferRepository).save(any(Transfer.class));
    }

    @Test
    void transfer_ShouldThrowException_WhenFromAndToCardsAreSame() {
        when(cardRepository.findByIdAndDeletedFalse(1L)).thenReturn(Optional.of(card));

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> transferService.transfer(user1, new TransferRequest(1L, 1L, BigDecimal.valueOf(10))));

        assertTrue(ex.getMessage().contains("Same cards"));
        verify(cardRepository, times(2)).findByIdAndDeletedFalse(1L);
    }

    @Test
    void transfer_ShouldThrowException_WhenUserFromNotSameUserTo() {
        when(cardRepository.findByIdAndDeletedFalse(1L)).thenReturn(Optional.of(card));
        when(cardRepository.findByIdAndDeletedFalse(4L)).thenReturn(Optional.of(cardUser2));

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> transferService.transfer(user1, new TransferRequest(1L, 4L, BigDecimal.valueOf(10))));

        assertTrue(ex.getMessage().contains("Cards do not belong to user"));

        verify(cardRepository).findByIdAndDeletedFalse(1L);
        verify(cardRepository).findByIdAndDeletedFalse(4L);
    }

    @Test
    void transfer_ShouldThrowException_WhenInsufficientFunds() {
        when(cardRepository.findByIdAndDeletedFalse(1L)).thenReturn(Optional.of(card));
        when(cardRepository.findByIdAndDeletedFalse(2L)).thenReturn(Optional.of(card2));

        TransferRequest transferRequest = new TransferRequest(2L, 1L, BigDecimal.valueOf(1000));

        InsufficientFundsException ex = assertThrows(InsufficientFundsException.class,
                () -> transferService.transfer(user1, transferRequest));

        assertTrue(ex.getMessage().contains("On card insufficient funds"));

        verify(cardRepository).findByIdAndDeletedFalse(1L);
        verify(cardRepository).findByIdAndDeletedFalse(2L);
    }

    @Test
    void transfer_ShouldThrowException_WhenAmountIsZero() {
        when(cardRepository.findByIdAndDeletedFalse(1L)).thenReturn(Optional.of(card));
        when(cardRepository.findByIdAndDeletedFalse(2L)).thenReturn(Optional.of(card2));

        TransferRequest transferRequest = new TransferRequest(2L, 1L, BigDecimal.valueOf(0));

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> transferService.transfer(user1, transferRequest));

        assertTrue(ex.getMessage().contains("Amount must be greater 0"));

        verify(cardRepository).findByIdAndDeletedFalse(1L);
        verify(cardRepository).findByIdAndDeletedFalse(2L);
    }

    @Test
    void transfer_ShouldThrowException_WhenCardIsBlocked() {
        when(cardRepository.findByIdAndDeletedFalse(1L)).thenReturn(Optional.of(card));
        when(cardRepository.findByIdAndDeletedFalse(3L)).thenReturn(Optional.of(cardBlocked));

        TransferRequest transferRequest = new TransferRequest(3L, 1L, BigDecimal.valueOf(10));

        CardBlockedException ex = assertThrows(CardBlockedException.class,
                () -> transferService.transfer(user1, transferRequest));

        assertTrue(ex.getMessage().contains("Card has blocked"));

        verify(cardRepository).findByIdAndDeletedFalse(1L);
        verify(cardRepository).findByIdAndDeletedFalse(3L);
    }

    @Test
    void getTransfersByUser_ShouldReturnAllTransfersByUser() {
        Page<Transfer> transferPage = new PageImpl<>(List.of(transfer));

        when(transferRepository.findByFromOwner(eq(user1), any(Pageable.class))).thenReturn(transferPage);

        Page<TransferResponse> actual = transferService.getTransfersByUser(user1, 0, 10);

        assertNotNull(actual);
        assertEquals(transfer.getFrom().getId(), actual.getContent().get(0).from());
        assertEquals(transfer.getTo().getId(), actual.getContent().get(0).to());

        verify(transferRepository).findByFromOwner(eq(user1), any(Pageable.class));
    }

    @Test
    void getTransfers_ShouldReturnAllTransfersByUser() {
        Page<Transfer> transferPage = new PageImpl<>(List.of(transfer));

        when(userRepository.findByIdAndDeletedFalse(1L)).thenReturn(Optional.ofNullable(user1));
        when(transferRepository.findByFromOwner(eq(user1), any(Pageable.class))).thenReturn(transferPage);

        Page<TransferResponse> actual = transferService.getTransfers(1L, 0, 10);

        assertNotNull(actual);
        assertEquals(transfer.getFrom().getId(), actual.getContent().get(0).from());
        assertEquals(transfer.getTo().getId(), actual.getContent().get(0).to());

        verify(transferRepository).findByFromOwner(eq(user1), any(Pageable.class));
        verify(userRepository).findByIdAndDeletedFalse(1L);
    }

    @Test
    void getTransfers_ShouldReturnAllTransfers() {
        Page<Transfer> transferPage = new PageImpl<>(List.of(transfer));

        when(transferRepository.findAll(any(Pageable.class))).thenReturn(transferPage);

        Page<TransferResponse> actual = transferService.getTransfers(0L, 0, 10);

        assertNotNull(actual);
        assertEquals(transfer.getFrom().getId(), actual.getContent().get(0).from());
        assertEquals(transfer.getTo().getId(), actual.getContent().get(0).to());

        verify(transferRepository).findAll(any(Pageable.class));
    }

    @Test
    void getTransfers_ShouldThrowException_WhenUserNotFound() {
        when(userRepository.findByIdAndDeletedFalse(10L)).thenReturn(Optional.empty());

        UsernameNotFoundException ex = assertThrows(UsernameNotFoundException.class,
                () -> transferService.getTransfers(10L, 0, 10));

        assertTrue(ex.getMessage().contains("User not found"));
        verify(userRepository).findByIdAndDeletedFalse(10L);
    }
}