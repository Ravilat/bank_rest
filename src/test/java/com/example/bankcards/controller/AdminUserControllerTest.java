package com.example.bankcards.controller;

import com.example.bankcards.controller.data.AdminUserControllerData;
import com.example.bankcards.dto.UserRequest;
import com.example.bankcards.dto.UserRoleUpdateRequest;
import com.example.bankcards.security.JwtAuthFilter;
import com.example.bankcards.service.UserService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(value = AdminUserController.class, excludeFilters = {
        @ComponentScan.Filter(type = FilterType.ASSIGNABLE_TYPE, classes = JwtAuthFilter.class)
})

@WithMockUser(username = "admin", roles = {"ADMIN"})
class AdminUserControllerTest {

    private static final String URL = "/api/admin/users";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserService userService;

    @Autowired
    private ObjectMapper objectMapper;


    @Test
    void shouldReturnAllUsers() throws Exception {

        when(userService.getAllUsers(null, 0, 20))
                .thenReturn(AdminUserControllerData.pagesWithNullRole);

        mockMvc.perform(get(URL + "/all")
                        .param("page", "0")
                        .param("size", "20"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].login").value("Ivanov"))
                .andExpect(jsonPath("$.content[0].fullName").value("Ivanov Ivan"))
                .andExpect(jsonPath("$.content[0].roles").value("ADMIN"))
                .andExpect(jsonPath("$.content[0].registrationDate").value("2020-10-05T12:20:00"))
                .andExpect(jsonPath("$.content[1].login").value("Petrov"))
                .andExpect(jsonPath("$.content[1].fullName").value("Petrov Petr"))
                .andExpect(jsonPath("$.content[1].roles").value("USER"))
                .andExpect(jsonPath("$.content[1].registrationDate").value("2021-11-06T13:30:00"));

        verify(userService).getAllUsers(null, 0, 20);
    }

    @Test
    void shouldReturnUserByID() throws Exception {

        when(userService.getUserById(1L))
                .thenReturn(AdminUserControllerData.user1);

        mockMvc.perform(get(URL + "/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.login").value("Ivanov"))
                .andExpect(jsonPath("$.fullName").value("Ivanov Ivan"))
                .andExpect(jsonPath("$.roles").value("ADMIN"))
                .andExpect(jsonPath("$.registrationDate").value("2020-10-05T12:20:00"));

        verify(userService).getUserById(1L);

    }


    @Test
    void shouldCreateNewUser() throws Exception {
        when(userService.createUser(any(UserRequest.class)))
                .thenReturn(AdminUserControllerData.user1);

        UserRequest request = new UserRequest("Ivanov", "Ivanov Ivan", "Hddf-45653ds");

        mockMvc.perform(post(URL)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.login").value("Ivanov"))
                .andExpect(jsonPath("$.fullName").value("Ivanov Ivan"))
                .andExpect(jsonPath("$.roles").value("ADMIN"))
                .andExpect(jsonPath("$.registrationDate").value("2020-10-05T12:20:00"));

        verify(userService).createUser(any(UserRequest.class));
    }

    @Test
    void shouldUpdateRoleUser() throws Exception {

        when(userService.updateRole(eq(1L), any(UserRoleUpdateRequest.class)))
                .thenReturn(AdminUserControllerData.user1);

        UserRoleUpdateRequest rolesUpdate = new UserRoleUpdateRequest("USER", "ADMIN");

        mockMvc.perform(patch(URL + "/1/roles")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(rolesUpdate)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.login").value("Ivanov"))
                .andExpect(jsonPath("$.fullName").value("Ivanov Ivan"))
                .andExpect(jsonPath("$.roles").value("ADMIN"))
                .andExpect(jsonPath("$.registrationDate").value("2020-10-05T12:20:00"));

        verify(userService).updateRole(eq(1L), any(UserRoleUpdateRequest.class));
    }


    @Test
    void shouldDeleteUser() throws Exception {
        doNothing().when(userService).markToDelete(1L);

        mockMvc.perform(delete(URL + "/1")
                        .with(csrf()))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));
        verify(userService).markToDelete(1L);
    }

    @Test
    void shouldActivateDeletedUser() throws Exception {

        doNothing().when(userService).activateUser(1L);

        mockMvc.perform(patch(URL + "/activate/1")
                        .with(csrf()))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));
        verify(userService).activateUser(1L);
    }
}