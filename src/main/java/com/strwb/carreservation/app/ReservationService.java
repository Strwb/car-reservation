package com.strwb.carreservation.app;

import static java.util.Collections.shuffle;
import static lombok.AccessLevel.PRIVATE;

import com.strwb.carreservation.app.model.Car;
import com.strwb.carreservation.app.model.Reservation;
import com.strwb.carreservation.app.model.ReservationRequest;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@FieldDefaults(makeFinal = true, level = PRIVATE)
public class ReservationService {

    // comes from properties
    static final Duration LOCK_TTL = Duration.ofSeconds(10);

    CarStorage carStorage;
    LockStorage lockStorage;
    ReservationStorage reservationStorage;

    public ReservationService(
            CarStorage carStorage,
            LockStorage lockStorage,
            ReservationStorage reservationStorage
    ) {
        this.carStorage = carStorage;
        this.lockStorage = lockStorage;
        this.reservationStorage = reservationStorage;
    }

    public Optional<Reservation> reserve(ReservationRequest request) {
        Instant start = request.start();
        Instant end = reservationEnd(request);

        return getCars(request).stream()
                .map(car -> tryBook(car.id(), start, end))
                .flatMap(Optional::stream)
                .findFirst();
    }

    private List<Car> getCars(ReservationRequest request) {
        var cars = carStorage.getCarsByType(request.carType());
        // ensures fair distribution of cars & fair share between
        shuffle(cars);
        return cars;
    }

    private Instant reservationEnd(ReservationRequest request) {
        return request.start().plus(Duration.ofDays(request.days()));
    }

    private Optional<Reservation> tryBook(
            UUID carId,
            Instant start,
            Instant end
    ) {
        Optional<Lock> lock = lockStorage.tryAcquire(carId, LOCK_TTL);

        if (lock.isEmpty()) {
            return Optional.empty(); // UNSUCCESSFUL SCENARIO 1: another thread is currently booking this car
        }
        try (Lock _ = lock.get()) {
            var currentReservations = reservationStorage.reservationsFor(carId);
            // car is already booked at that time
            if (hasOverlap(currentReservations, start, end)) {
                return Optional.empty(); // UNSUCCESSFUL SCENARIO 2: select car already has reservation at that time
            }
            var reservation = reservationStorage.book(carId, start, end);
            return Optional.of(reservation);
        } // lock release at the end of this block
    }

    public boolean hasOverlap(List<Reservation> reservations, Instant start, Instant end) {
        return reservations.stream()
                .anyMatch(reservation -> reservation.overlaps(start, end));
    }
}
