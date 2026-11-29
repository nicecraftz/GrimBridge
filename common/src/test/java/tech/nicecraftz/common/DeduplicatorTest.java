package tech.nicecraftz.common;

import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DeduplicatorTest {
    private final AtomicLong now = new AtomicLong();
    private final Deduplicator deduplicator = new Deduplicator(Duration.ofSeconds(10), now::get);

    @Test
    void blocksRepeatsOnlyWithinTheWindow() {
        assertTrue(deduplicator.firstSeen("steve ban"));
        now.addAndGet(Duration.ofSeconds(9).toNanos());
        assertFalse(deduplicator.firstSeen("steve ban"));
        now.addAndGet(Duration.ofSeconds(1).toNanos());
        assertTrue(deduplicator.firstSeen("steve ban"));
    }

    @Test
    void differentKeysDontBlockEachOther() {
        assertTrue(deduplicator.firstSeen("steve kick"));
        assertTrue(deduplicator.firstSeen("steve ban"));
        assertTrue(deduplicator.firstSeen("alex kick"));
    }

    @Test
    void zeroWindowNeverBlocks() {
        Deduplicator disabled = new Deduplicator(Duration.ZERO, now::get);
        assertTrue(disabled.firstSeen("steve ban"));
        assertTrue(disabled.firstSeen("steve ban"));
    }
}
