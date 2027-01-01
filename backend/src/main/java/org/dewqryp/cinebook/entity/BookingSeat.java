package org.dewqryp.cinebook.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Objects;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(
        uniqueConstraints = @UniqueConstraint(name = "uk_booking_screening_seat",
                columnNames = {"booking_id", "screening_seat_id"}
        )
)
public class BookingSeat {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(nullable = false)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(nullable = false, name = "booking_id")
    private Booking booking;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(nullable = false, name = "screening_seat_id")
    private ScreeningSeat screeningSeat;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    public void prePersist() {
        if(createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }

    public BookingSeat(Booking booking, ScreeningSeat screeningSeat) {
        this.booking = Objects.requireNonNull(booking);
        this.screeningSeat = Objects.requireNonNull(screeningSeat);
        if(!booking.getScreening().getId().equals(screeningSeat.getScreening().getId())){
            throw new IllegalArgumentException("Screening seat does not belong to this booking");
        }

    }
}
