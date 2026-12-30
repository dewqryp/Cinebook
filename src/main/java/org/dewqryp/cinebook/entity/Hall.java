package org.dewqryp.cinebook.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.Objects;

@Entity
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Getter
public class Hall {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(nullable = false)
    private Long id;

    @Column(nullable = false, length = 100)
    @Size(min = 3, max = 100)
    @Setter
    @NotBlank
    private String name;

    @Column(nullable = false)
    @Min(1)
    @Max(300)
    @NotNull
    @Setter
    private Integer capacity;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cinema_id", nullable = false)
    @Setter
    private Cinema cinema;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    @PrePersist
    public void prePersist() {
        if(createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }

    public Hall(String name, Integer capacity, Cinema cinema) {
        this.name = name;
        this.capacity = capacity;
        this.cinema = Objects.requireNonNull(cinema);
    }
}
