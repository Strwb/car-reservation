package com.strwb.carreservation.app.support;

import static java.time.ZoneOffset.UTC;
import static lombok.AccessLevel.PRIVATE;

import lombok.Setter;
import lombok.experimental.FieldDefaults;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.Period;
import java.time.ZoneId;

@FieldDefaults(level = PRIVATE)
public class MutableClock extends Clock {

    @Setter
    Instant instant;

    public MutableClock() {
        this.instant = Instant.now(systemUTC());
    }

    @Override
    public ZoneId getZone() {
        return UTC;
    }

    @Override
    public Clock withZone(ZoneId zone) {
        throw new UnsupportedOperationException();
    }

    @Override
    public Instant instant() {
        return this.instant;
    }

    public void advanceBy(Duration duration) {
        this.instant = this.instant.plus(duration);
    }

    public void advanceBy(Period period) {
        this.instant = this.instant.atOffset(UTC).plus(period).toInstant();
    }
}
