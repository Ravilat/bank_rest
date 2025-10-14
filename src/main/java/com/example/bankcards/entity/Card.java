package com.example.bankcards.entity;


import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Entity
@Table(name = "cards")
public class Card {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Setter
    @Column(name = "card_number")
    private String encryptedNumber;

    @Setter
    @Column(name = "owner_name")
    private String ownerName;

    @Setter
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User owner;

    @Setter
    @Column(name = "expiry_date")
    @NotNull
    private LocalDate expiryDate;

    @Setter
    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private CardStatus status;

    @Setter
    @Column(name = "balance")
    private BigDecimal balance;

    @Setter
    @Column(name = "deleted", nullable = false)
    private boolean deleted = false;

    @Column(name = "date_creation", updatable = false)
    @CreationTimestamp
    private LocalDateTime creationDate;

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Card card = (Card) o;
        return Objects.equals(id, card.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
