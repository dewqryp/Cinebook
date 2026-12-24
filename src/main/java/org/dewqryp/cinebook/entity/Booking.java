package org.dewqryp.cinebook.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Booking {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(nullable = false)
    private Long id;

    @Column(nullable = false, unique = true, updatable = false, length = 36)
    private String bookingNumber;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(nullable = false, name = "user_id")
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(nullable = false, name = "screening_id")
    private Screening screening;

    @Enumerated(EnumType.STRING)
    @NotNull
    @Column(nullable = false)
    private BookingStatus status;

    @NotNull
    @Column(nullable = false)
    @DecimalMin(value = "0.00")
    @DecimalMax(value = "99999.99")
    @Digits(integer = 5, fraction = 2)
    private BigDecimal totalPrice;

    @Column(nullable = false)
    private LocalDateTime expiresAt;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    public void prePersist() {
        LocalDateTime now = LocalDateTime.now();
        createdAt = now;
        updatedAt = now;
        if (bookingNumber == null) {
            bookingNumber = UUID.randomUUID().toString();
        }
    }

    @PreUpdate
    public void preUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public Booking(User user, Screening screening, LocalDateTime expiresAt, BigDecimal totalPrice) {
        this.user = Objects.requireNonNull(user);
        this.screening = Objects.requireNonNull(screening);
        this.expiresAt = Objects.requireNonNull(expiresAt);
        status = BookingStatus.PENDING;
        this.totalPrice = Objects.requireNonNull(totalPrice);
        if (totalPrice.signum() <= 0) {
            throw new IllegalArgumentException("Price must be greater than zero");
        }
    }
}
