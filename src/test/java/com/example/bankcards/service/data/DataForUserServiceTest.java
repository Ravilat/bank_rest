package com.example.bankcards.service.data;

import com.example.bankcards.entity.Role;
import com.example.bankcards.entity.User;

import java.util.HashSet;
import java.util.Set;

public class DataForUserServiceTest {

    public static User getUser1() {
        User user = new User();
        user.setId(1L);
        user.setLogin("admin");
        user.setPassword("Admin-123456");
        user.setFullName("Ivan Ivanov");
        user.setRoles(new HashSet<>(Set.of(Role.ADMIN)));
        user.setDeleted(false);
        return user;
    }

    public static User getUser2() {
        User user = new User();
        user.setId(2L);
        user.setLogin("user");
        user.setPassword("User-123456");
        user.setFullName("Petr Petrov");
        user.setRoles(new HashSet<>(Set.of(Role.USER)));
        user.setDeleted(false);
        return user;
    }

    public static User getUser3() {
        User user = new User();
        user.setId(3L);
        user.setLogin("user3");
        user.setPassword("User-123456");
        user.setFullName("Petr Ivanov");
        user.setRoles(new HashSet<>(Set.of(Role.USER)));
        user.setDeleted(true);
        return user;
    }
}
