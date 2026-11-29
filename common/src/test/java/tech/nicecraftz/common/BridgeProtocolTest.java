package tech.nicecraftz.common;

import org.junit.jupiter.api.Test;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class BridgeProtocolTest {

    @Test
    void roundTripsCommand() throws IOException {
        assertEquals("ban Steve cheating ✓", BridgeProtocol.decode(BridgeProtocol.encode("ban Steve cheating ✓")));
    }

    @Test
    void staysCompatibleWithTheOriginalWriteUtfFormat() {
        // 2-byte big-endian length followed by the (modified) UTF-8 bytes.
        assertArrayEquals(new byte[]{0, 3, 'b', 'a', 'n'}, BridgeProtocol.encode("ban"));
    }

    @Test
    void rejectsTruncatedOrTrailingData() {
        assertThrows(IOException.class, () -> BridgeProtocol.decode(new byte[]{0, 5, 'b'}));
        assertThrows(IOException.class, () -> BridgeProtocol.decode(new byte[]{0, 1, 'b', 'x'}));
        assertThrows(IOException.class, () -> BridgeProtocol.decode(new byte[0]));
    }

    @Test
    void refusesCommandsTooLongToEncode() {
        assertThrows(IllegalArgumentException.class, () -> BridgeProtocol.encode("x".repeat(70_000)));
    }
}
