package tech.nicecraftz.common;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.function.LongSupplier;

/**
 * Remembers keys for a fixed window so the same action isn't repeated while it is still fresh.
 */
public final class Deduplicator {
    private final long windowNanos;
    private final LongSupplier nanoClock;
    private final Map<String, Long> lastSeen = new HashMap<>();

    public Deduplicator(Duration window) {
        this(window, System::nanoTime);
    }

    Deduplicator(Duration window, LongSupplier nanoClock) {
        if (window.isNegative()) {
            throw new IllegalArgumentException("The window can't be negative");
        }
        this.windowNanos = window.toNanos();
        this.nanoClock = nanoClock;
    }

    /** @return true the first time a key is seen within the window, false for repeats */
    public synchronized boolean firstSeen(String key) {
        if (windowNanos == 0) {
            return true;
        }
        long now = nanoClock.getAsLong();
        lastSeen.values().removeIf(seenAt -> now - seenAt >= windowNanos);
        return lastSeen.putIfAbsent(key, now) == null;
    }
}
