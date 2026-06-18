package com.strwb.carreservation.app;

import com.strwb.carreservation.app.model.Reservation;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface ReservationStorage {

    Reservation book(UUID carId, Instant start, Instant end);

    List<Reservation> reservationsFor(UUID carId);
}
