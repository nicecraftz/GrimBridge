package tech.nicecraftz.common;

import java.io.IOException;

/**
 * The proxy's decision about a plugin message received from a backend server.
 */
public sealed interface IncomingCommand {

    /** The command is well formed and allowed: run it. */
    record Accepted(String command) implements IncomingCommand {
    }

    /** The command is well formed but not in the allowlist. */
    record Rejected(String command) implements IncomingCommand {
    }

    /** The message couldn't be read as a single-line command. */
    record Malformed(String reason) implements IncomingCommand {
    }

    static IncomingCommand evaluate(byte[] data, CommandAllowlist allowlist) {
        String command;
        try {
            command = BridgeProtocol.decode(data).strip();
        } catch (IOException e) {
            return new Malformed("unreadable message (" + e.getMessage() + ")");
        }
        if (command.isEmpty()) {
            return new Malformed("empty command");
        }
        if (command.chars().anyMatch(Character::isISOControl)) {
            return new Malformed("command contains control characters");
        }
        return allowlist.isAllowed(command) ? new Accepted(command) : new Rejected(command);
    }
}
