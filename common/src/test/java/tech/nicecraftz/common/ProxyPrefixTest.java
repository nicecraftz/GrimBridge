package tech.nicecraftz.common;

import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ProxyPrefixTest {
    private final ProxyPrefix prefix = new ProxyPrefix("proxy:");

    @Test
    void stripsOnlyTheLeadingPrefix() {
        assertEquals(Optional.of("ban Steve proxy: abuse"), prefix.strip("proxy:ban Steve proxy: abuse"));
        assertEquals(Optional.of("ban Steve"), prefix.strip("  PROXY: ban Steve "));
    }

    @Test
    void ignoresCommandsWithoutThePrefix() {
        assertEquals(Optional.empty(), prefix.strip("ban Steve"));
        assertEquals(Optional.empty(), prefix.strip("say proxy:ban Steve"));
    }

    @Test
    void returnsEmptyCommandWhenOnlyThePrefixIsGiven() {
        assertEquals(Optional.of(""), prefix.strip("proxy:"));
    }

    @Test
    void refusesBlankPrefix() {
        assertThrows(IllegalArgumentException.class, () -> new ProxyPrefix(" "));
    }
}
