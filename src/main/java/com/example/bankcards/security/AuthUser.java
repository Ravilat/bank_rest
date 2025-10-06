package com.example.bankcards.security;

import com.example.bankcards.entity.Role;
import com.example.bankcards.entity.User;
import lombok.Getter;
import lombok.Setter;
import org.springframework.lang.NonNull;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Objects;

@Getter
@Setter
public class AuthUser extends org.springframework.security.core.userdetails.User {

    @NonNull
    private User user;

    public AuthUser(@NonNull User user) {
        super(user.getLogin(), user.getPassword(), user.getRoles());
        this.user = user;
    }

    public static AuthUser safeGet() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null) {
            return null;
        }
        Object principal = auth.getPrincipal();
        if (principal instanceof AuthUser) {
            return (AuthUser) principal;
        } else {
            return null;
        }
    }

    public static AuthUser get() {
        return Objects.requireNonNull(safeGet(), "No authorized user found");
    }

    public static User authUser() {
        return get().getUser();
    }

    public static long authId() {
        return get().getUser().getId();
    }

    public boolean hasRole(Role role) {
        return user.hasRole(role);
    }

}
