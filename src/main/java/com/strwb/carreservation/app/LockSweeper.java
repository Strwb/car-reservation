package com.strwb.carreservation.app;

import static lombok.AccessLevel.PRIVATE;

import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.Instant;

@Component
@FieldDefaults(makeFinal = true, level = PRIVATE)
public class LockSweeper {

    LockStorage lockStorage;
    Clock clock;

    public LockSweeper(LockStorage lockStorage, Clock clock) {
        this.lockStorage = lockStorage;
        this.clock = clock;
    }

    @Scheduled(fixedDelayString = "${cache.lock.sweep-interval:PT1M}")
    void sweep() {
        lockStorage.clearLocksPastTtl(Instant.now(clock));
    }
}
