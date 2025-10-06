package com.example.bankcards.repository;

import com.example.bankcards.entity.Transfer;
import com.example.bankcards.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TransferRepository extends JpaRepository<Transfer, Long> {

    @EntityGraph(attributePaths = {"from", "to"})
    Page<Transfer> findByFromOwner(User user, Pageable pageable);

    @EntityGraph(attributePaths = {"from", "to"})
    Page<Transfer> findAll(Pageable pageable);
}
