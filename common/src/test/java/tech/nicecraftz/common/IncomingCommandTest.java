package tech.nicecraftz.common;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

class IncomingCommandTest {
    private final CommandAllowlist allowlist = CommandAllowlist.parse(List.of("ban"));

    @Test
    void acceptsAllowedCommands() {
        IncomingCommand result = IncomingCommand.evaluate(BridgeProtocol.encode("  ban Steve cheating "), allowlist);
        assertEquals(new IncomingCommand.Accepted("ban Steve cheating"), result);
    }

    @Test
    void rejectsCommandsOutsideTheAllowlist() {
        IncomingCommand result = IncomingCommand.evaluate(BridgeProtocol.encode("op Steve"), allowlist);
        assertEquals(new IncomingCommand.Rejected("op Steve"), result);
    }

    @Test
    void refusesMalformedMessages() {
        assertInstanceOf(IncomingCommand.Malformed.class, IncomingCommand.evaluate(new byte[]{1}, allowlist));
        assertInstanceOf(IncomingCommand.Malformed.class, IncomingCommand.evaluate(BridgeProtocol.encode("   "), allowlist));
        assertInstanceOf(IncomingCommand.Malformed.class, IncomingCommand.evaluate(BridgeProtocol.encode("ban Steve\nop Steve"), allowlist));
    }
}
