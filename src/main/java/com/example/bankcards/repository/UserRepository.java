package com.example.bankcards.repository;

import com.example.bankcards.entity.Role;
import com.example.bankcards.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    @EntityGraph(attributePaths = "roles")
    Page<User> findAllByDeletedFalse(Pageable pageable);

    @EntityGraph(attributePaths = "roles")
    @Query("SELECT u FROM User u WHERE u.id IN (" +
            "SELECT u2.id FROM User u2 JOIN u2.roles r WHERE r = :role AND u2.deleted=false)")
    Page<User> findByRolesContainingAndDeletedFalse(@Param("role") Role role, Pageable pageable);

    Optional<User> findByIdAndDeletedFalse(Long id);

    Optional<User> findByIdAndDeletedTrue(Long id);

    boolean existsUserByLogin(String login);

    @EntityGraph(attributePaths = "roles")
    Optional<User> findByLogin(String login);

}
