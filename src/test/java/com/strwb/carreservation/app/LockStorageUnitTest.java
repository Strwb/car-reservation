package com.strwb.carreservation.app;

import com.strwb.carreservation.app.support.MutableClock;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class LockStorageUnitTest {

    static final Instant NOW = Instant.parse("2024-01-01T12:00:00Z");
    static final Duration TTL = Duration.ofSeconds(10);

    MutableClock clock = new MutableClock();
    LockStorage sut = new InMemLockStorage(clock);

    @Test
    void tryAcquireOnFreeCarReturnsLock() {
        assertThat(sut.tryAcquire(UUID.randomUUID(), TTL)).isPresent();
    }

    @Test
    void shouldSuccessfullyAcquireLock() {
        // given
        var carId = UUID.randomUUID();
        // when
        sut.tryAcquire(carId, TTL);
        // then
        assertThat(sut.isLocked(carId)).isTrue();
    }

    @Test
    void shouldReturnNoLockOnUnknownId() {
        assertThat(sut.isLocked(UUID.randomUUID())).isFalse();
    }

    @Test
    void shouldClearLocksPastTtl() {
        // given
        clock.setInstant(NOW);
        var carId = UUID.randomUUID();
        sut.tryAcquire(carId, TTL);

        // when
        clock.advanceBy(TTL.plusSeconds(1));
        sut.clearLocksPastTtl(clock.instant());

        // then
        assertThat(sut.isLocked(carId)).isFalse();
    }

    @Test
    void shouldReturnNoLockOnAlreadyLockedCar() {
        // given
        var carId = UUID.randomUUID();
        // when
        sut.tryAcquire(carId, TTL);

        // then
        assertThat(sut.tryAcquire(carId, TTL)).isEmpty(); // second attempt while first lock is still held
    }

    @Test
    void shouldFreeLockAfterTryBlock() {
        // given
        var carId = UUID.randomUUID();

        // when
        try (Lock _ = sut.tryAcquire(carId, TTL).orElseThrow()) {
            assertThat(sut.isLocked(carId)).isTrue();
        }

        // then
        assertThat(sut.isLocked(carId)).isFalse();
        assertThat(sut.tryAcquire(carId, TTL)).isPresent();
    }
}
