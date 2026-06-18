package com.strwb.carreservation.app;

import static lombok.AccessLevel.PRIVATE;

import lombok.experimental.FieldDefaults;

import java.util.concurrent.atomic.AtomicBoolean;

@FieldDefaults(makeFinal = true, level = PRIVATE)
public class Lock implements AutoCloseable {
    Runnable onClose;

    public Lock(Runnable onClose) {
        this.onClose = onClose;
    }

    @Override
    public void close() {
            onClose.run();
    }
}
