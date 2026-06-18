package com.strwb.carreservation.app;

import static com.strwb.carreservation.app.model.Car.CarType.SEDAN;
import static com.strwb.carreservation.app.model.Car.CarType.SUV;
import static com.strwb.carreservation.app.model.Car.CarType.VAN;
import static org.assertj.core.api.Assertions.assertThat;

import com.strwb.carreservation.app.model.Car;
import com.strwb.carreservation.app.model.Reservation;
import com.strwb.carreservation.app.model.ReservationRequest;
import com.strwb.carreservation.app.support.MutableClock;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

class ReservationServiceUnitTest {

    static final Instant START = Instant.parse("2024-06-01T00:00:00Z");

    MutableClock clock = new MutableClock();
    CarStorage carStorage = new InMemCarStorage();
    ReservationStorage reservationStorage = new InMemReservationStorage(clock);
    ReservationService sut = new ReservationService(carStorage, new InMemLockStorage(clock), reservationStorage);
    UUID sedanId;

    @BeforeEach
    void setUp() {
        // Seed 1 car per type
        sedanId = UUID.randomUUID();
        carStorage.save(new Car(sedanId, SEDAN));
        carStorage.save(new Car(UUID.randomUUID(), SUV));
        carStorage.save(new Car(UUID.randomUUID(), VAN));
    }

    @Test
    void shouldMakeReservation() {
        //given
        var request = new ReservationRequest(SEDAN, START, 2);

        // when
        Optional<Reservation> result = sut.reserve(request);

        // then
        assertThat(result).isPresent();
        assertThat(result.get().carId()).isEqualTo(sedanId);
        assertThat(result.get().start()).isEqualTo(START);
        assertThat(result.get().end()).isEqualTo(START.plus(Duration.ofDays(2)));
    }

    @Test
    void reserveHappyPathReservationIsPersistedInStorage() {
        // given
        var request = new ReservationRequest(SEDAN, START, 2);

        // when
        Optional<Reservation> result = sut.reserve(request);

        // then
        assertThat(result).isPresent();
        assertThat(reservationStorage.reservationsFor(sedanId)).containsExactly(result.get());
    }

    @Test
    void reserveInventoryExhaustedForWindowSecondCallReturnsEmpty() {
        // given
        var request = new ReservationRequest(SEDAN, START, 2);

        // when
        Optional<Reservation> first = sut.reserve(request);
        Optional<Reservation> second = sut.reserve(request); // same window, 1 SEDAN only

        // then
        assertThat(first).isPresent();
        assertThat(second).isEmpty();
    }
}
