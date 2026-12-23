package org.dewqryp.cinebook.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Objects;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(
        uniqueConstraints = @UniqueConstraint(name = "uk_screening_seat",
                columnNames = {"screening_id", "seat_id"}
        )
)
public class ScreeningSeat {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(nullable = false)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(nullable = false, name = "screening_id")
    private Screening screening;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(nullable = false, name = "seat_id")
    private Seat seat;

    @Enumerated(value = EnumType.STRING)
    @NotNull
    @Column(nullable = false, length = 20)
    private ScreeningSeatStatus status;

    @NotNull
    @Column(nullable = false)
    private LocalDateTime createdAt;

    @PrePersist
    public void prePersist() {
        if(createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }

    public ScreeningSeat(Screening screening, Seat seat, ScreeningSeatStatus status) {
        this.screening = Objects.requireNonNull(screening);
        this.seat = Objects.requireNonNull(seat);
        if (!screening.getHall().getId().equals(seat.getHall().getId())) {
            throw new IllegalArgumentException(
                    "Seat must belong to the screening hall"
            );
        }
        this.status = Objects.requireNonNull(status);
    }

}
