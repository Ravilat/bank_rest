package com.example.bankcards.controller;


import com.example.bankcards.dto.LoginRequest;
import com.example.bankcards.dto.UserRequest;
import com.example.bankcards.security.JwtUtil;
import com.example.bankcards.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "AUTHENTICATION", description = "Вход и регистрация пользователей")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;
    private final UserService userService;

    public AuthController(AuthenticationManager authenticationManager, JwtUtil jwtUtil, UserService userService) {
        this.authenticationManager = authenticationManager;
        this.jwtUtil = jwtUtil;
        this.userService = userService;
    }

    @PostMapping("/login")
    @Operation(summary = "Аутентификация пользователя")
    public String login(@Valid @RequestBody LoginRequest loginRequest) {

        Authentication auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginRequest.login(), loginRequest.password()));

        return jwtUtil.generateToken((UserDetails) auth.getPrincipal());
    }


    @PostMapping("/register")
    @Operation(summary = "Регистрация нового пользователя", description = "Для регистрации пользователя нужен логин (уникальный)," +
            " полное имя и пароль. Роль нового пользователя: USER." +
            " Пароль должен быть длиной от 8 до 50 символов, в пароле должны быть минимум" +
            " одна прописная буква, одна строчная буква и одна цифра.")
    public ResponseEntity<Void> register(@Valid @RequestBody UserRequest userRequest) {
        userService.createUser(userRequest);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

}
