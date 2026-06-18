package com.strwb.carreservation.app.model;

import com.strwb.carreservation.app.model.Car.CarType;

import java.time.Instant;
import java.util.UUID;

public record Reservation(
        UUID id,
        UUID carId,
        Instant start,
        Instant end,
        Instant reservedAt
) {

    public boolean overlaps(Instant otherStart, Instant otherEnd) {
        return start.isBefore(otherEnd) && otherStart.isBefore(end);
    }
}
