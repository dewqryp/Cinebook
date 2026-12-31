package org.dewqryp.cinebook.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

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
    @Setter
    private Integer rowNumber;

    @Column(name = "seat_number", nullable = false)
    @Min(1)
    @Max(100)
    @NotNull
    @Setter
    private Integer seatNumber;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "hall_id", nullable = false)
    @NotNull
    @Setter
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
        if (rowNumber == null || rowNumber < 1 || rowNumber > 50) {
            throw new IllegalArgumentException("Row number must be between 1 and 50");
        }

        if (seatNumber == null || seatNumber < 1 || seatNumber > 100) {
            throw new IllegalArgumentException("Seat number must be between 1 and 100");
        }

        this.rowNumber = rowNumber;
        this.seatNumber = seatNumber;
        this.hall = Objects.requireNonNull(hall, "Hall must not be null");
    }

    public void updateCoordinates(Integer rowNumber, Integer seatNumber) {
        if (rowNumber == null || rowNumber < 1 || rowNumber > 50) {
            throw new IllegalArgumentException("Invalid row number");
        }

        if (seatNumber == null || seatNumber < 1 || seatNumber > 100) {
            throw new IllegalArgumentException("Invalid seat number");
        }

        this.rowNumber = rowNumber;
        this.seatNumber = seatNumber;
    }

}
