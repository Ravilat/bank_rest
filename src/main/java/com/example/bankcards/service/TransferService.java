package com.example.bankcards.service;

import com.example.bankcards.dto.TransferRequest;
import com.example.bankcards.dto.TransferResponse;
import com.example.bankcards.dto.UserResponse;
import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.Transfer;
import com.example.bankcards.entity.User;
import com.example.bankcards.exception.CardNotFoundException;
import com.example.bankcards.exception.InsufficientFundsException;
import com.example.bankcards.repository.CardRepository;
import com.example.bankcards.repository.TransferRepository;
import com.example.bankcards.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Set;
import java.util.stream.Collectors;

import static com.example.bankcards.service.validator.CardValidator.validateCardStatus;

@Service
@Transactional
public class TransferService {

    private final CardRepository cardRepository;
    private final TransferRepository transferRepository;
    private final UserRepository userRepository;

    public TransferService(CardRepository cardRepository, TransferRepository transferRepository, UserRepository userRepository) {
        this.cardRepository = cardRepository;
        this.transferRepository = transferRepository;
        this.userRepository = userRepository;
    }

    public TransferResponse transfer(User user, TransferRequest transferRequest) {
        Card from = cardRepository.findByIdAndDeletedFalse(transferRequest.from())
                .orElseThrow(() -> new CardNotFoundException(transferRequest.from()));
        Card to = cardRepository.findByIdAndDeletedFalse(transferRequest.to())
                .orElseThrow(() -> new CardNotFoundException(transferRequest.to()));
        if (from.getId().equals(to.getId())) {
            throw new IllegalArgumentException("Same cards");
        }
        validateCardStatus(from);
        validateCardStatus(to);
        if (!from.getOwner().equals(user) || !to.getOwner().equals(user)) {
            throw new IllegalArgumentException("Cards do not belong to user");
        }
        BigDecimal amount = transferRequest.amount();
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be greater 0");
        }
        if (from.getBalance().compareTo(amount) < 0) {
            throw new InsufficientFundsException("On card insufficient funds");
        }
        Transfer transfer = new Transfer();
        transfer.setFrom(from);
        transfer.setTo(to);
        transfer.setAmount(amount);
        from.setBalance(from.getBalance().subtract(amount));
        to.setBalance(to.getBalance().add(amount));
        transferRepository.save(transfer);

        return new TransferResponse(
                transfer.getId(),
                from.getId(),
                to.getId(),
                amount,
                transfer.getTransferDate()
        );
    }

    @Transactional(readOnly = true)
    public Page<TransferResponse> getTransfersByUser(User user, int page, int size) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("transferDate").descending());
        Page<Transfer> transfers = transferRepository.findByFromOwner(user, pageable);
        return transfers.map(this::mapToResponse);
    }

    @Transactional(readOnly = true)
    public Page<TransferResponse> getTransfers(Long userId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("transferDate").descending());
        Page<Transfer> transfers;

        if (userId != null && userId > 0) {
            User user = userRepository.findByIdAndDeletedFalse(userId)
                    .orElseThrow(() -> new UsernameNotFoundException("User not found"));
            transfers = transferRepository.findByFromOwner(user, pageable);
        } else {
            transfers = transferRepository.findAll(pageable);
        }
        return transfers.map(this::mapToResponse);
    }

    private TransferResponse mapToResponse(Transfer transfer) {
        return new TransferResponse(transfer.getId(),
                transfer.getFrom().getId(),
                transfer.getTo().getId(),
                transfer.getAmount(),
                transfer.getTransferDate()
        );
    }
}
