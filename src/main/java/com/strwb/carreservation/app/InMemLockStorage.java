package com.strwb.carreservation.app;

import static java.util.UUID.randomUUID;
import static lombok.AccessLevel.PRIVATE;

import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Component
@FieldDefaults(makeFinal = true, level = PRIVATE)
public class InMemLockStorage implements LockStorage {

    ConcurrentHashMap<UUID, LockEntry> cache;
    Clock clock;

    public InMemLockStorage(Clock clock) {
        this.cache = new ConcurrentHashMap<>();
        this.clock = clock;
    }

    @Override
    public boolean isLocked(UUID carId) {
        return Optional.ofNullable(cache.get(carId))
                .map(entry -> entry.activeUntil().isAfter(Instant.now(clock)))
                .orElse(false);
    }

    @Override
    public Optional<Lock> tryAcquire(UUID carId, Duration ttl) {
        var now = Instant.now(clock);
        // randomUUID() here generates unique per-thread id to prevent the following scenario:
        // Given a single car
        // 1. Thread A get the lock
        // 2. Processing on A takes too long, the lock in storage is freed
        // 3. Thread B get the lock on the same car
        // 4. While B has the lock, A finishes processing and releases the lock
        // 5. With the id A can't release the lock because it has wrong lockId
        var newLock = new LockEntry(randomUUID(), now.plus(ttl));

        var computed = cache.compute(
                carId,
                (k, existing) ->
                        (existing == null || existing.activeUntil().isBefore(now)) ?
                                newLock :
                                existing
        );

        if (computed.equals(newLock)) {
            // cache.remove will remove only if the value provided is identical to value in map
            return Optional.of(new Lock(() -> cache.remove(carId, newLock)));
        }
        return Optional.empty();
    }

    @Override
    public void clearLocksPastTtl(Instant now) {
        cache.entrySet().removeIf(entry -> entry.getValue().activeUntil.isBefore(now));
    }

    private record LockEntry(UUID lockId, Instant activeUntil) {
    }
}
