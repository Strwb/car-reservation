package com.strwb.carreservation.app.model;

import com.strwb.carreservation.app.model.Car.CarType;
import lombok.NonNull;

import java.time.Duration;
import java.time.Instant;
import java.util.Objects;

public record ReservationRequest(
        @NonNull CarType carType,
        @NonNull Instant start,
        int days
) {

    public ReservationRequest {
        if (days <= 0) {
            throw new IllegalArgumentException("Number of days must be greater than 0, was: " + days);
        }
    }
}
