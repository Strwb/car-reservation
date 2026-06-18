package com.strwb.carreservation.app.model;

import lombok.NonNull;

import java.util.UUID;

public record Car(
        @NonNull UUID id,
        @NonNull CarType carType
) {

    public enum CarType {
        SEDAN,
        SUV,
        VAN
    }
}
