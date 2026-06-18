package com.strwb.carreservation.app;

import java.time.Duration;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

public interface LockStorage {

    boolean isLocked(UUID carId);

    Optional<Lock> tryAcquire(UUID carId, Duration ttl);

    void clearLocksPastTtl(Instant now);
}
