package org.dewqryp.cinebook.entity;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class ScreeningSeatStateTest {

    private ScreeningSeat screeningSeat;

    @BeforeEach
    void setUp() {
        Movie movie = new Movie("A Movie", "Description", 120, AgeRating.PG_13);
        Cinema cinema = new Cinema("A Cinema", "Address");
        Hall hall = new Hall("Hall A", 100, cinema);
        Screening screening = new Screening(movie, hall,
                LocalDateTime.of(2027, 1, 1, 10, 0),
                LocalDateTime.of(2027, 1, 1, 12, 0),
                new BigDecimal("25.00"));
        ReflectionTestUtils.setField(screening, "id", 1L);
        ReflectionTestUtils.setField(hall, "id", 2L);
        Seat seat = new Seat(1, 1, hall);
        screeningSeat = new ScreeningSeat(screening, seat, ScreeningSeatStatus.AVAILABLE);
    }

    @Test
    void supportsAvailableHeldBookedAndReleasedLifecycle() {
        screeningSeat.hold();
        assertEquals(ScreeningSeatStatus.HELD, screeningSeat.getStatus());

        screeningSeat.markBooked();
        assertEquals(ScreeningSeatStatus.BOOKED, screeningSeat.getStatus());

        screeningSeat.releaseBookedSeat();
        assertEquals(ScreeningSeatStatus.AVAILABLE, screeningSeat.getStatus());
    }

    @Test
    void cannotHoldAnAlreadyHeldSeat() {
        screeningSeat.hold();

        assertThrows(IllegalStateException.class, screeningSeat::hold);
        assertEquals(ScreeningSeatStatus.HELD, screeningSeat.getStatus());
    }

    @Test
    void cannotMarkAvailableSeatBookedWithoutACompletedHold() {
        assertThrows(IllegalStateException.class, screeningSeat::markBooked);
        assertEquals(ScreeningSeatStatus.AVAILABLE, screeningSeat.getStatus());
    }

    @Test
    void cannotReleaseASeatThatIsNotHeld() {
        assertThrows(IllegalStateException.class, screeningSeat::releaseHold);
        assertEquals(ScreeningSeatStatus.AVAILABLE, screeningSeat.getStatus());
    }
}
