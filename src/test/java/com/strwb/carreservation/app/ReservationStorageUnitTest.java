package com.strwb.carreservation.app;

import com.strwb.carreservation.app.model.Reservation;
import com.strwb.carreservation.app.support.MutableClock;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class ReservationStorageUnitTest {

    static final Instant NOW = Instant.parse("2024-01-01T12:00:00Z");
    static final Instant START = Instant.parse("2024-06-01T00:00:00Z");
    static final Instant END = START.plus(Duration.ofDays(3));

    MutableClock clock = new MutableClock();
    ReservationStorage sut = new InMemReservationStorage(clock);

    @Test
    void shouldMakeReservation() {
        // given
        clock.setInstant(NOW);
        var carId = UUID.randomUUID();

        // when
        Reservation r = sut.book(carId, START, END);

        // then
        assertThat(r.id()).isNotNull();
        assertThat(r.carId()).isEqualTo(carId);
        assertThat(r.start()).isEqualTo(START);
        assertThat(r.end()).isEqualTo(END);
        assertThat(r.reservedAt()).isEqualTo(NOW);
    }

    @Test
    void shouldReturnSavedReservation() {
        // given
        var carId = UUID.randomUUID();

        // when
        Reservation r = sut.book(carId, START, END);

        // then
        assertThat(sut.reservationsFor(carId)).containsExactly(r);
    }


    @Test
    void shouldReturnEmptyListForUnknownCarId() {
        assertThat(sut.reservationsFor(UUID.randomUUID())).isEmpty();
    }
}
