package com.example.bankcards.controller;

import com.example.bankcards.exception.CardNotFoundException;
import com.example.bankcards.security.JwtAuthFilter;
import com.example.bankcards.service.CardService;
import com.example.bankcards.service.TransferService;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static com.example.bankcards.controller.data.CardControllerData.*;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;


@WebMvcTest(value = AdminCardController.class, excludeFilters = {
        @ComponentScan.Filter(type = FilterType.ASSIGNABLE_TYPE, classes = JwtAuthFilter.class)
})
@WithMockUser(username = "admin", roles = {"ADMIN"})
class AdminCardControllerTest {

    private static final String URL = "/api/admin/cards";


    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CardService cardService;

    @MockitoBean
    private TransferService transferService;



    @Test
    void shouldReturnAllCardsWithoutUserFilter() throws Exception {

        when(cardService.getAllCardsForAdmin(null, "ACTIVE", 0, 20))
                .thenReturn(pagesWithNullUser);

        mockMvc.perform(get(URL + "/all")
                        .param("statusCard", "ACTIVE")
                        .param("page", "0")
                        .param("size", "20"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].encryptedNumber").value("1234"))
                .andExpect(jsonPath("$.content[0].cardStatus").value("ACTIVE"))
                .andExpect(jsonPath("$.content[0].ownerName").value("IVAN IVANOV"))
                .andExpect(jsonPath("$.content[0].expiryDate").value("2025-08"))
                .andExpect(jsonPath("$.content[0].balance").value("1000.01"))
                .andExpect(jsonPath("$.content[1].encryptedNumber").value("5678"))
                .andExpect(jsonPath("$.content[1].cardStatus").value("ACTIVE"))
                .andExpect(jsonPath("$.content[1].ownerName").value("PETR PETROV"))
                .andExpect(jsonPath("$.content[1].expiryDate").value("2023-07"))
                .andExpect(jsonPath("$.content[1].balance").value("2000.02"));

        verify(cardService).getAllCardsForAdmin(null, "ACTIVE", 0, 20);
    }

    @Test
    void shouldReturnAllCardsWithUser1Filter() throws Exception {

        when(cardService.getAllCardsForAdmin(1L, "Active", 0, 0))
                .thenReturn(pagesWithUser1);

        mockMvc.perform(get(URL + "/all")
                        .param("userId", "1")
                        .param("statusCard", "Active")
                        .param("page", "0")
                        .param("size", "0"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].encryptedNumber").value("1234"))
                .andExpect(jsonPath("$.content[0].cardStatus").value("ACTIVE"));

        verify(cardService).getAllCardsForAdmin(1L, "Active", 0, 0);
    }


    @Test
    void shouldReturnAllCardsFromUser() throws Exception {

        when(cardService.getAllCardsForAdmin(1L, null, 0, 0))
                .thenReturn(pagesWithUser1);

        mockMvc.perform(get(URL + "/user/1")
                        .param("page", "0")
                        .param("size", "0"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].encryptedNumber").value("1234"))
                .andExpect(jsonPath("$.content[0].cardStatus").value("ACTIVE"));

        verify(cardService).getAllCardsForAdmin(1L, null, 0, 0);
    }

    @Test
    void shouldReturnCardFromUserID() throws Exception {

        when(cardService.getCardById(1L))
                .thenReturn(card1);

        mockMvc.perform(get(URL + "/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.encryptedNumber").value("1234"))
                .andExpect(jsonPath("$.cardStatus").value("ACTIVE"));

        verify(cardService).getCardById(1L);
    }

    @Test
    void shouldCreateCard() throws Exception {

        when(cardService.createCard(1L))
                .thenReturn(card1);

        mockMvc.perform(post(URL)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.encryptedNumber").value("1234"))
                .andExpect(jsonPath("$.cardStatus").value("ACTIVE"));

        verify(cardService).createCard(1L);
    }

    @Test
    void shouldBlockCard() throws Exception {

        doNothing().when(cardService).blockCard(42L);

        mockMvc.perform(patch(URL + "/42/block")
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(content().string(""));

        verify(cardService).blockCard(42L);
    }

    @Test
    void shouldActivateCard() throws Exception {
        doThrow(new CardNotFoundException(999L))
                .when(cardService).activateCard(999L);

        mockMvc.perform(patch(URL + "/999/activate")
                        .with(csrf()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Card not found"))
                .andExpect(jsonPath("$.message").value("999"));

        verify(cardService).activateCard(999L);
    }

    @Test
    void shouldDeleteCard() throws Exception {
        doNothing().when(cardService).markToDeleteCard(42L);

        mockMvc.perform(delete(URL + "/42")
                        .with(csrf()))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));

        verify(cardService).markToDeleteCard(42L);
    }

}