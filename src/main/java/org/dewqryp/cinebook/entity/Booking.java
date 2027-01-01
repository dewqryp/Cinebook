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
    @DecimalMin(value = "0.01")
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
        this(user, screening, expiresAt, totalPrice, LocalDateTime.now());
    }

    public Booking(User user, Screening screening, LocalDateTime expiresAt, BigDecimal totalPrice, LocalDateTime now) {
        this.user = Objects.requireNonNull(user);
        this.screening = Objects.requireNonNull(screening);
        this.expiresAt = Objects.requireNonNull(expiresAt);
        status = BookingStatus.PENDING;
        this.totalPrice = Objects.requireNonNull(totalPrice);
        if (totalPrice.signum() <= 0) {
            throw new IllegalArgumentException("Price must be greater than zero");
        }

        if (!expiresAt.isAfter(Objects.requireNonNull(now))) {
            throw new IllegalArgumentException("Booking is expired");
        }
    }

    public void confirm(){
        confirm(LocalDateTime.now());
    }

    public void confirm(LocalDateTime now) {
        if (status == BookingStatus.PENDING && expiresAt.isAfter(Objects.requireNonNull(now))) {
            status = BookingStatus.CONFIRMED;
        }
        else {
            throw new IllegalStateException("Booking cannot be confirmed");
        }
    }

    public void expire(){
        expire(LocalDateTime.now());
    }

    public void expire(LocalDateTime now) {
        if (status == BookingStatus.PENDING && !expiresAt.isAfter(Objects.requireNonNull(now))) {
            status = BookingStatus.EXPIRED;
        }
        else {
            throw new IllegalStateException("Booking cannot be expired");
        }
    }

    public void cancel() {
        cancel(LocalDateTime.now());
    }

    public void cancel(LocalDateTime now) {
        if (status != BookingStatus.PENDING && status != BookingStatus.CONFIRMED) {
            throw new IllegalStateException("Booking cannot be cancelled");
        }

        LocalDateTime cancellationDeadline = screening.getStartTime().minusHours(2);

        if (Objects.requireNonNull(now).isAfter(cancellationDeadline)) {
            throw new IllegalStateException("Cancellation deadline has passed");
        }

        status = BookingStatus.CANCELLED;
    }
}
