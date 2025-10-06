package com.example.bankcards.repository;

import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.CardStatus;
import com.example.bankcards.entity.User;
import jakarta.validation.constraints.NotNull;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface CardRepository extends JpaRepository<Card, Long> {

    Optional<Card> findByIdAndDeletedFalse(Long id);

    Page<Card> findAllByDeletedFalse(Pageable pageable);

    @Query("SELECT c FROM Card c WHERE c.owner=:owner AND c.status=:status AND c.deleted=false")
    Page<Card> findAllByOwnerAndStatus(@Param("owner") User owner, @Param("status") CardStatus status, Pageable pageable);

    @Query("SELECT c FROM Card c WHERE c.owner=:owner AND c.deleted=false")
    Page<Card> findAllByOwner(@Param("owner") User owner, Pageable pageable);

    @Query("SELECT c FROM Card c WHERE c.status=:status AND c.deleted=false")
    Page<Card> findAllByStatus(@Param("status") CardStatus status, Pageable pageable);

    List<Card> findAllByExpiryDateBeforeAndStatus(@NotNull LocalDate expiryDate, CardStatus status);

}
