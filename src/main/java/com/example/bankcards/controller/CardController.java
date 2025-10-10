package com.example.bankcards.controller;

import com.example.bankcards.dto.CardResponse;
import com.example.bankcards.dto.TransferRequest;
import com.example.bankcards.dto.TransferResponse;
import com.example.bankcards.entity.User;
import com.example.bankcards.security.AuthUser;
import com.example.bankcards.service.CardService;
import com.example.bankcards.service.TransferService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cards")
@Tag(name = "CARDS", description = "Управление картами с правами USER и ADMIN")
public class CardController {
    private final CardService cardService;
    private final TransferService transferService;

    public CardController(CardService cardService, TransferService transferService) {
        this.cardService = cardService;
        this.transferService = transferService;
    }


    @GetMapping()
    @Operation(summary = "Получение списка карт", description = "Получение списка карт текущего пользователя," +
            " возможна фильтрация по статусу карты (ACTIVE, BLOCKED, EXPIRED)")
    public ResponseEntity<Page<CardResponse>> getMyCards(
            @Parameter(description = "Статус карты (ACTIVE, BLOCKED, EXPIRED) для сортировки (опционально)")
            @RequestParam(required = false) String cardStatus,
            @Parameter(description = "Номер страницы (начиная с 0)")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Количество записей на странице")
            @RequestParam(defaultValue = "20") int size) {
        User user = AuthUser.authUser();
        Page<CardResponse> cards = cardService.getAllCardsForUser(user, cardStatus, page, size);
        return ResponseEntity.ok(cards);
    }

    @GetMapping("/transfers/all")
    @Operation(summary = "Получение списка переводов", description = "Получение списка переводов текущего пользователя")
    public ResponseEntity<Page<TransferResponse>> getMyTransfers(
            @Parameter(description = "Номер страницы (начиная с 0)")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Количество записей на странице")
            @RequestParam(defaultValue = "20") int size) {
        User user = AuthUser.authUser();
        Page<TransferResponse> transfers = transferService.getTransfersByUser(user, page, size);
        return ResponseEntity.ok(transfers);
    }

    @GetMapping("/{cardId}/balance")
    @Operation(summary = "Просмотр баланса текущего пользователя", description =
            "Возвращает кроме баланса другие данные карты: срок действия, " +
                    "имя пользователя, статус, последние цифры номера")
    public ResponseEntity<CardResponse> getBalance(
            @Parameter(description = "ID карты для просмотра баланса")
            @PathVariable Long cardId) {
        User user = AuthUser.authUser();
        return ResponseEntity.ok(cardService.getCardByUser(cardId, user));
    }


    @PostMapping("/{cardId}/block")
    @Operation(summary = "Запрос на блокировку карты", description = "Блокирует карту по ID")
    public ResponseEntity<Void> requestBlockCard(
            @Parameter(description = "ID карты для блокировки")
            @PathVariable Long cardId) {
        User user = AuthUser.authUser();
        cardService.requestBlockCard(cardId, user);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/transfer")
    @Operation(summary = "Перевод с карты на карту", description = "Возможен перевод только между картами текущего пользователя")
    public ResponseEntity<TransferResponse> transfer(@Valid @RequestBody TransferRequest transferRequest) {
        User user = AuthUser.authUser();
        TransferResponse response = transferService.transfer(user, transferRequest);
        return ResponseEntity.ok(response);
    }

}
