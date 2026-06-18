package com.strwb.carreservation.app;

import static java.time.Instant.now;
import static java.util.UUID.randomUUID;
import static lombok.AccessLevel.PRIVATE;

import com.strwb.carreservation.app.model.Reservation;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.Instant;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;

@Component
@FieldDefaults(makeFinal = true, level = PRIVATE)
public class InMemReservationStorage implements ReservationStorage {

//    Map<CarId, List<Reservation>> byCar;
    // One car can have many reservations made on it but for different dates
    ConcurrentHashMap<UUID, List<Reservation>> storage;
    Clock clock;

    public InMemReservationStorage(Clock clock) {
        this.storage = new ConcurrentHashMap<>();
        this.clock = clock;
    }

    @Override
    public Reservation book(UUID carId, Instant start, Instant end) {
        var reservation = new Reservation(randomUUID(), carId, start, end, now(clock));
        storage.compute(carId, (key, reservations) -> {
            if (reservations == null) {
                return Collections.singletonList(reservation);
            }

            return Stream.concat(
                    Stream.of(reservation),
                    reservations.stream()
            ).toList();
        });
        return reservation;
    }

    @Override
    public List<Reservation> reservationsFor(UUID carId) {
        return storage.getOrDefault(carId, List.of());
    }
}
