package com.example.bankcards.service;

import com.example.bankcards.dto.UserRequest;
import com.example.bankcards.dto.UserResponse;
import com.example.bankcards.dto.UserRoleUpdateRequest;
import com.example.bankcards.entity.Role;
import com.example.bankcards.entity.User;
import com.example.bankcards.repository.UserRepository;
import com.example.bankcards.service.data.DataForUserServiceTest;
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
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @InjectMocks
    private UserService userService;

    private User user1;
    private User user2;
    private User user3;

    @BeforeEach
    void setUp() {
        user1 = DataForUserServiceTest.getUser1();
        user2 = DataForUserServiceTest.getUser2();
        user3 = DataForUserServiceTest.getUser3();
    }

    @Test
    void getAllUsers_ShouldReturnUsersResponseWithRoles() {

        Page<User> users = new PageImpl<>(List.of(user1));
        when(userRepository.findByRolesContainingAndDeletedFalse(eq(Role.ADMIN), any(Pageable.class))).thenReturn(users);

        Page<UserResponse> actual = userService.getAllUsers("admin", 0, 10);

        assertNotNull(actual.getContent());
        assertEquals(1, actual.getContent().size());
        assertEquals(actual.getContent().get(0).fullName(), user1.getFullName());

        verify(userRepository).findByRolesContainingAndDeletedFalse(eq(Role.ADMIN), any(Pageable.class));
    }

    @Test
    void getAllUsers_ShouldThrowException_WhenRoleIsInvalid() {

        String invalidRole = "admnn";

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> userService.getAllUsers(invalidRole, 0, 10)
        );

        assertTrue(exception.getMessage().contains("No enum constant"));
    }

    @Test
    void getAllUsers_ShouldReturnAllUsersResponse() {

        Page<User> users = new PageImpl<>(List.of(user1, user2));
        when(userRepository.findAllByDeletedFalse(any(Pageable.class))).thenReturn(users);

        Page<UserResponse> actual = userService.getAllUsers(null, 0, 10);

        assertNotNull(actual.getContent());
        assertEquals(2, actual.getContent().size());
        assertEquals(actual.getContent().get(0).fullName(), user1.getFullName());
        assertEquals(actual.getContent().get(1).fullName(), user2.getFullName());

        verify(userRepository).findAllByDeletedFalse(any(Pageable.class));
    }

    @Test
    void getUserById_ShouldReturnUserResponseById() {

        when(userRepository.findByIdAndDeletedFalse(1L)).thenReturn(Optional.of(user1));

        UserResponse actual = userService.getUserById(1L);
        assertNotNull(actual);
        assertEquals(actual.fullName(), user1.getFullName());

        verify(userRepository).findByIdAndDeletedFalse(1L);
    }

    @Test
    void getUserById_ShouldThrowException_WhenUserNotFound() {

        when(userRepository.findByIdAndDeletedFalse(1L)).thenReturn(Optional.empty());

        UsernameNotFoundException ex = assertThrows(UsernameNotFoundException.class, () -> userService.getUserById(1L));

        assertEquals("User not found", ex.getMessage());

        verify(userRepository).findByIdAndDeletedFalse(1L);
    }

    @Test
    void createUser_ShouldCreateUserResponse() {
        when(userRepository.existsUserByLogin(anyString())).thenReturn(false);
        when(userRepository.save(any(User.class))).thenReturn(null);
        when(passwordEncoder.encode(anyString())).thenReturn("password");
        UserRequest userRequest = new UserRequest(user1.getLogin(), user1.getFullName(), user1.getPassword());

        UserResponse actual = userService.createUser(userRequest);

        assertNotNull(actual);
        assertEquals(user1.getFullName(), actual.fullName());
        assertTrue(actual.roles().toString().contains("USER"));

        verify(passwordEncoder).encode(anyString());
        verify(userRepository).save(any(User.class));
        verify(userRepository).existsUserByLogin(anyString());
        verify(userRepository).save(argThat(savedUser -> savedUser.getRoles().contains(Role.USER)));
    }

    @Test
    void createUser_ShouldThrowException_WhenUserAlreadyExists() {

        when(userRepository.existsUserByLogin(anyString())).thenReturn(true);
        UserRequest userRequest = new UserRequest(user1.getLogin(), user1.getFullName(), user1.getPassword());

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> userService.createUser(userRequest));

        assertTrue(ex.getMessage().contains("Login exists"));

        verify(userRepository).existsUserByLogin(anyString());
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void updateRole_ShouldUpdateRole_AddNewRole() {
        when(userRepository.findByIdAndDeletedFalse(2L)).thenReturn(Optional.of(user2));

        UserRoleUpdateRequest updateRequest = new UserRoleUpdateRequest("ADMIN", null);
        UserResponse actual = userService.updateRole(2L, updateRequest);
        assertNotNull(actual);
        assertTrue(actual.roles().contains("ADMIN"));
        verify(userRepository).findByIdAndDeletedFalse(2L);
    }

    @Test
    void updateRole_ShouldUpdateRole_RemoveRole() {
        when(userRepository.findByIdAndDeletedFalse(2L)).thenReturn(Optional.of(user2));
        UserRoleUpdateRequest updateRequest = new UserRoleUpdateRequest(null, "USER");
        UserResponse actual = userService.updateRole(2L, updateRequest);
        assertNotNull(actual);
        assertTrue(actual.roles().isEmpty());
        verify(userRepository).findByIdAndDeletedFalse(2L);
    }

    @Test
    void updateRole_ShouldThrowException_WhenRoleIsInvalid() {
        when(userRepository.findByIdAndDeletedFalse(2L)).thenReturn(Optional.of(user2));
        UserRoleUpdateRequest updateRequest = new UserRoleUpdateRequest("Usep", null);
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> userService.updateRole(2L, updateRequest));
        assertTrue(ex.getMessage().contains("Invalid role: "));
        verify(userRepository).findByIdAndDeletedFalse(2L);
    }

    @Test
    void markToDelete_ShouldSetDeletedFlagTrue() {
        when(userRepository.findByIdAndDeletedFalse(2L)).thenReturn(Optional.of(user2));
        assertFalse(user2.isDeleted());
        userService.markToDelete(2L);
        assertTrue(user2.isDeleted());
        verify(userRepository).findByIdAndDeletedFalse(2L);
    }

    @Test
    void activateUser_ShouldSetDeletedFlagTFalse() {
        when(userRepository.findByIdAndDeletedTrue(3L)).thenReturn(Optional.of(user3));
        assertTrue(user3.isDeleted());
        userService.activateUser(3L);
        assertFalse(user3.isDeleted());
        verify(userRepository).findByIdAndDeletedTrue(3L);
    }

    @Test
    void updateProfile_ShouldUpdateLoginAndFullNameAndPassword() {
        when(userRepository.existsUserByLogin(anyString())).thenReturn(false);
        when(userRepository.findByIdAndDeletedFalse(1L)).thenReturn(Optional.of(user1));
        when(passwordEncoder.encode(anyString())).thenReturn("password");
        UserRequest userRequest = new UserRequest("petrovich", "Semen Petrovich", "Petr-123456");

        UserResponse actual = userService.updateProfile(user1, userRequest);
        assertNotNull(actual);
        assertEquals("petrovich", actual.login());
        assertEquals("Semen Petrovich", actual.fullName());

        verify(userRepository).existsUserByLogin(anyString());
        verify(userRepository).findByIdAndDeletedFalse(1L);
        verify(passwordEncoder).encode("Petr-123456");
    }

    @Test
    void updateProfile_ShouldNoUpdateIfLoginAndFullNameAndPasswordIsNull() {
        when(userRepository.findByIdAndDeletedFalse(1L)).thenReturn(Optional.of(user1));
        UserRequest userRequest = new UserRequest(null, null, null);

        UserResponse actual = userService.updateProfile(user1, userRequest);
        assertNotNull(actual);
        assertEquals(user1.getLogin(), actual.login());
        assertEquals(user1.getFullName(), actual.fullName());

        verify(userRepository).findByIdAndDeletedFalse(1L);
    }
}