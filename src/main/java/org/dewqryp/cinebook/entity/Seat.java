package org.dewqryp.cinebook.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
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
        uniqueConstraints = @UniqueConstraint(name = "uk_seat_hall_row_number",
                columnNames = {"hall_id", "row_number", "seat_number"}
        )
)
public class Seat {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(nullable = false)
    private Long id;

    @Column(name = "row_number", nullable = false)
    @Min(1)
    @Max(50)
    @NotNull
    private Integer rowNumber;

    @Column(name = "seat_number", nullable = false)
    @Min(1)
    @Max(100)
    @NotNull
    private Integer seatNumber;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "hall_id", nullable = false)
    private Hall hall;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    @PrePersist
    public void prePersist() {
        if(createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }

    public Seat(Integer rowNumber, Integer seatNumber, Hall hall) {
        this.rowNumber = rowNumber;
        this.seatNumber = seatNumber;
        this.hall = Objects.requireNonNull(hall);
    }

}
