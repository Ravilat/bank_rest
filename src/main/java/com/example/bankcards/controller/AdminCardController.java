package com.example.bankcards.controller;

import com.example.bankcards.dto.CardResponse;
import com.example.bankcards.dto.TransferResponse;
import com.example.bankcards.service.CardService;
import com.example.bankcards.service.TransferService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/cards")
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "ADMIN CARDS", description = "Управление картами с правами администратора")
public class AdminCardController {

    private final CardService cardService;
    private final TransferService transferService;

    public AdminCardController(CardService cardService, TransferService transferService) {
        this.cardService = cardService;
        this.transferService = transferService;
    }

    @GetMapping("/all")
    @Operation(summary = "Получение всех карт", description = "Сортировка по имени пользователя," +
            " возможна фильтрация по пользователю (ID)," +
            " по статусу карты (ACTIVE, BLOCKED, EXPIRED)," +
            " по пользователю и статусу")
    public ResponseEntity<Page<CardResponse>> getAllCards(
            @Parameter(description = "ID пользователя для сортировки (опционально)")
            @RequestParam(required = false) Long userId,
            @Parameter(description = "Статус карты (ACTIVE, BLOCKED, EXPIRED) для сортировки (опционально)")
            @RequestParam(required = false) String statusCard,
            @Parameter(description = "Номер страницы (начиная с 0)")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Количество записей на странице")
            @RequestParam(defaultValue = "20") int size) {
        Page<CardResponse> cards = cardService.getAllCardsForAdmin(userId, statusCard, page, size);
        return ResponseEntity.ok(cards);
    }

    @GetMapping("/user/{userId}")
    @Operation(summary = "Получение всех карт по пользователю", description = "Сортировка по времени создания карт")
    public ResponseEntity<Page<CardResponse>> getCardsFromUser(
            @Parameter(description = "Номер страницы (начиная с 0)")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Количество записей на странице")
            @RequestParam(defaultValue = "20") int size,
            @Parameter(description = "ID пользователя, по которому возвращаются карты")
            @PathVariable Long userId) {
        Page<CardResponse> cards = cardService.getAllCardsForAdmin(userId, null, page, size);
        return ResponseEntity.ok(cards);
    }

    @GetMapping("/{cardId}")
    @Operation(summary = "Получение карты по ID", description = "")
    public ResponseEntity<CardResponse> getCardById(
            @Parameter(description = "ID карты")
            @PathVariable Long cardId) {
        CardResponse card = cardService.getCardById(cardId);
        return ResponseEntity.ok(card);
    }

    @PostMapping
    @Operation(summary = "Создание карты", description = "Карта создается по ID пользователя, случайная генерация номера")
    public ResponseEntity<CardResponse> createCard(
            @RequestBody Long userId) {
        CardResponse cardResponse = cardService.createCard(userId);
        return ResponseEntity.ok(cardResponse);
    }

    @PatchMapping("/{id}/block")
    @Operation(summary = "Блокировка карты", description = "Блокировка карты по ID")
    public ResponseEntity<Void> blockCard(
            @Parameter(description = "ID карты для блокировки")
            @PathVariable Long id) {
        cardService.blockCard(id);
        return ResponseEntity.ok().build();
    }

    @PatchMapping("/{id}/activate")
    @Operation(summary = "Активация карты", description = "Активация карты по ID (после блокировки)")
    public ResponseEntity<Void> activateCard(
            @Parameter(description = "ID карты для активации")
            @PathVariable Long id) {
        cardService.activateCard(id);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Удаление карты", description = "Удаление карты по ID " +
            "(не удаляет из базы, помечает как удаленную)")
    public ResponseEntity<Void> deleteCard(
            @Parameter(description = "ID карты для удаления")
            @PathVariable Long id) {
        cardService.markToDeleteCard(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/transfers")
    @Operation(summary = "Получение списка переводов", description = "Возвращает список всех переводов, " +
            "сортировка по дате перевода, " +
            "возможна фильтрация по пользователю (userId)")
    public ResponseEntity<Page<TransferResponse>> getTransfers(
            @Parameter(description = "ID пользователя для фильтрации переводов (опционально)")
            @RequestParam(required = false) Long userId,
            @Parameter(description = "Номер страницы (начиная с 0)")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Количество записей на странице")
            @RequestParam(defaultValue = "20") int size) {
        Page<TransferResponse> transfers = transferService.getTransfers(userId, page, size);
        return ResponseEntity.ok(transfers);
    }

}
