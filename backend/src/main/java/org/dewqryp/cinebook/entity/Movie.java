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
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Movie {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(nullable = false)
    private Long id;

    @Column(nullable = false, length = 255)
    @Setter
    @Size(min = 1, max = 255)
    @NotBlank
    private String title;

    @Column(length = 500)
    @Setter
    @Size(max = 500)
    private String description;

    @Column(nullable = false)
    @Min(1)
    @Max(500)
    @Setter
    @NotNull
    private Integer durationMinutes;

    @Column(nullable = false, length = 10)
    @Enumerated(EnumType.STRING)
    @NotNull
    @Setter
    private AgeRating ageRating;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    @PrePersist
    public void prePersist() {
        if(createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }

    public Movie(String title, String description, Integer durationMinutes, AgeRating ageRating) {
        this.title = Objects.requireNonNull(title, "Title is required");
        this.description = description;
        this.durationMinutes = Objects.requireNonNull(durationMinutes, "Duration is required");
        this.ageRating = Objects.requireNonNull(ageRating, "Age rating is required");
    }

}
