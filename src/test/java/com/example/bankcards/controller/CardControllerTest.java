package com.example.bankcards.controller;

import com.example.bankcards.controller.data.TransfersData;
import com.example.bankcards.dto.TransferRequest;
import com.example.bankcards.entity.User;
import com.example.bankcards.security.AuthUser;
import com.example.bankcards.security.JwtAuthFilter;
import com.example.bankcards.service.CardService;
import com.example.bankcards.service.TransferService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static com.example.bankcards.controller.data.CardControllerData.card1;
import static com.example.bankcards.controller.data.CardControllerData.pagesWithUser1;
import static com.example.bankcards.controller.data.TransfersData.pagesTransfers;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(value = CardController.class, excludeFilters = {
        @ComponentScan.Filter(type = FilterType.ASSIGNABLE_TYPE, classes = JwtAuthFilter.class)
})
@WithMockUser(username = "user", roles = {"USER"})
class CardControllerTest {

    private final String URL = "/api/cards";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CardService cardService;

    @MockitoBean
    private TransferService transferService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void shouldReturnAllCardsByAuthUser() throws Exception {

        try (MockedStatic<AuthUser> authMock = Mockito.mockStatic(AuthUser.class)) {
            User user = new User();
            authMock.when(AuthUser::authUser).thenReturn(user);

            when(cardService.getAllCardsForUser(user, "ACTIVE", 0, 20))
                    .thenReturn(pagesWithUser1);

            mockMvc.perform(get(URL)
                            .param("cardStatus", "ACTIVE")
                            .param("page", "0")
                            .param("size", "20"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.content").isArray())
                    .andExpect(jsonPath("$.content[0].encryptedNumber").value("1234"))
                    .andExpect(jsonPath("$.content[0].cardStatus").value("ACTIVE"))
                    .andExpect(jsonPath("$.content[0].ownerName").value("IVAN IVANOV"))
                    .andExpect(jsonPath("$.content[0].expiryDate").value("2025-08"))
                    .andExpect(jsonPath("$.content[0].balance").value("1000.01"));

            verify(cardService).getAllCardsForUser(user, "ACTIVE", 0, 20);
        }
    }

    @Test
    void shouldReturnAllTransfersByAuthUser() throws Exception {
        try (MockedStatic<AuthUser> authMock = Mockito.mockStatic(AuthUser.class)) {
            User user = new User();
            authMock.when(AuthUser::authUser).thenReturn(user);

            when(transferService.getTransfersByUser(user, 0, 20))
                    .thenReturn(pagesTransfers);

            mockMvc.perform(get(URL + "/transfers/all")
                            .param("page", "0")
                            .param("size", "20"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.content").isArray())
                    .andExpect(jsonPath("$.content[0].from").value("1"))
                    .andExpect(jsonPath("$.content[0].to").value("2"))
                    .andExpect(jsonPath("$.content[0].amount").value("100"))
                    .andExpect(jsonPath("$.content[0].transferDate").value("2020-10-10T10:10:00"));

            verify(transferService).getTransfersByUser(user, 0, 20);
        }
    }

    @Test
    void shouldReturnBalanceAuthUser() throws Exception {
        try (MockedStatic<AuthUser> authMock = Mockito.mockStatic(AuthUser.class)) {
            User user = new User();
            authMock.when(AuthUser::authUser).thenReturn(user);

            when(cardService.getCardByUser(1L, user))
                    .thenReturn(card1);

            mockMvc.perform(get(URL + "/1/balance"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.balance").value("1000.01"));

            verify(cardService).getCardByUser(1L, user);
        }
    }

    @Test
    void shouldBlockCard() throws Exception {

        try (MockedStatic<AuthUser> authMock = Mockito.mockStatic(AuthUser.class)) {
            User user = new User();
            authMock.when(AuthUser::authUser).thenReturn(user);
            doNothing().when(cardService).requestBlockCard(1L, user);

            mockMvc.perform(post(URL + "/1/block")
                            .with(csrf()))
                    .andExpect(status().isNoContent())
                    .andExpect(content().string(""));

            verify(cardService).requestBlockCard(1L, user);
        }
    }

    @Test
    void shouldMakeTransfer() throws Exception {
        try (MockedStatic<AuthUser> authMock = Mockito.mockStatic(AuthUser.class)) {
            User user = new User();
            authMock.when(AuthUser::authUser).thenReturn(user);

            when(transferService.transfer(eq(user), any(TransferRequest.class)))
                    .thenReturn(TransfersData.transferResponse1);

            mockMvc.perform(post(URL + "/transfer")
                            .with(csrf())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(TransfersData.transferRequest)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.from").value("1"))
                    .andExpect(jsonPath("$.to").value("2"))
                    .andExpect(jsonPath("$.amount").value("100"))
                    .andExpect(jsonPath("$.transferDate").value("2020-10-10T10:10:00"));

            verify(transferService).transfer(eq(user), any(TransferRequest.class));
        }
    }
}