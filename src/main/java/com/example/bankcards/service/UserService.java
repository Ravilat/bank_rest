package com.example.bankcards.service;

import com.example.bankcards.dto.UserRequest;
import com.example.bankcards.dto.UserResponse;
import com.example.bankcards.dto.UserRoleUpdateRequest;
import com.example.bankcards.entity.Role;
import com.example.bankcards.entity.User;
import com.example.bankcards.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;
import java.util.stream.Collectors;

import static com.example.bankcards.service.validator.PasswordValidator.validatePassword;

@Service
@Transactional
@Slf4j
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public Page<UserResponse> getAllUsers(String role, int page, int size) {

        Role roleEnum;
        Page<User> users;
        Pageable pageable = PageRequest.of(page, size, Sort.by("fullName").ascending());

        if (role != null && !role.isEmpty()) {
            roleEnum = Role.valueOf(role.toUpperCase());
            users = userRepository.findByRolesContainingAndDeletedFalse(roleEnum, pageable);
        } else {
            users = userRepository.findAllByDeletedFalse(pageable);
        }
        return users.map(this::mapToResponse);
    }


    @Transactional(readOnly = true)
    public UserResponse getUserById(Long userId) {
        User user = userRepository.findByIdAndDeletedFalse(userId)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));
        return mapToResponse(user);
    }

    public UserResponse createUser(UserRequest userRequest) {
        User user = new User();
        String login = userRequest.login();
        if (userRepository.existsUserByLogin(login)) {
            throw new IllegalArgumentException("Login exists");
        }
        user.setLogin(login);
        user.setFullName(userRequest.fullName());
        user.setRoles(Set.of(Role.USER));
        user.setDeleted(false);
        String password = userRequest.password();
        validatePassword(password);
        String encodedPassword = passwordEncoder.encode(password);
        user.setPassword(encodedPassword);
        userRepository.save(user);
        return mapToResponse(user);
    }

    public UserResponse updateRole(Long userId, UserRoleUpdateRequest request) {
        User user = userRepository.findByIdAndDeletedFalse(userId)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));
        try {
            if (request.add() != null) {
                user.getRoles().add(Role.valueOf(request.add()));
            }
            if (request.remove() != null) {
                user.getRoles().remove(Role.valueOf(request.remove()));
            }
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid role: " + e.getMessage());
        }
        return mapToResponse(user);
    }

    public void markToDelete(Long userId) {
        User user = userRepository.findByIdAndDeletedFalse(userId)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));
        user.setDeleted(true);
    }

    public void activateUser(Long userId) {
        User user = userRepository.findByIdAndDeletedTrue(userId)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));
        user.setDeleted(false);
    }

    public UserResponse updateProfile(User user, UserRequest userRequest) {
        User userPer = userRepository.findByIdAndDeletedFalse(user.getId())
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));
        String newLogin = userRequest.login();
        String newFullName = userRequest.fullName();
        String newPassword = userRequest.password();

        if (newLogin != null && !newLogin.equals(user.getLogin())) {
            if (userRepository.existsUserByLogin(newLogin)) {
                throw new IllegalArgumentException("Login exists");
            }
            userPer.setLogin(newLogin);
        }
        if (newFullName != null && !newFullName.isEmpty()) {
            userPer.setFullName(newFullName);
        }
        if (newPassword != null) {
            validatePassword(newPassword);
            userPer.setPassword(passwordEncoder.encode(newPassword));
        }
        return mapToResponse(userPer);
    }

    private UserResponse mapToResponse(User user) {
        return new UserResponse(
                user.getId(),
                user.getLogin(),
                user.getFullName(),
                user.getRoles().stream()
                        .map(Enum::name)
                        .collect(Collectors.toSet()),
                user.getRegistrationDate());
    }
}
