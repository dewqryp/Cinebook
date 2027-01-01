package org.dewqryp.cinebook.repository;

import org.dewqryp.cinebook.entity.Booking;
import org.dewqryp.cinebook.entity.BookingStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface BookingRepository extends JpaRepository<Booking,Long> {
    @EntityGraph(attributePaths = {"user", "screening", "screening.movie", "screening.hall"})
    List<Booking> findAllByUserId(Long userId);

    @EntityGraph(attributePaths = {"user", "screening", "screening.movie", "screening.hall"})
    Optional<Booking> findByIdAndUserId(Long id, Long userId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select booking from Booking booking where booking.id = :id and booking.user.id = :userId")
    Optional<Booking> findByIdAndUserIdForUpdate(@Param("id") Long id, @Param("userId") Long userId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select booking from Booking booking where booking.status = :status and booking.expiresAt <= :now order by booking.id")
    List<Booking> findExpiredBookingsForUpdate(
            @Param("status") BookingStatus status,
            @Param("now") LocalDateTime now);

    List<Booking> findAllByStatusAndExpiresAtLessThanEqual(BookingStatus status, LocalDateTime now);
    boolean existsByScreeningId(Long screeningId);
    boolean existsByUserId(Long userId);
}
