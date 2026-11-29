package tech.nicecraftz.spigot;

import ac.grim.grimac.api.AbstractCheck;
import ac.grim.grimac.api.GrimUser;
import ac.grim.grimac.api.event.events.CommandExecuteEvent;
import org.jetbrains.annotations.NotNull;
import tech.nicecraftz.common.Deduplicator;
import tech.nicecraftz.common.ProxyPrefix;

import java.util.Optional;
import java.util.UUID;
import java.util.function.Supplier;
import java.util.logging.Logger;

/**
 * Takes Grim punishment commands that start with the proxy prefix and sends them to the proxy instead.
 * Grim calls this off the server thread.
 */
final class GrimCommandListener implements CommandExecuteEvent.SupplierHandler {
    private final Logger logger;
    private final ProxyPrefix prefix;
    private final Deduplicator deduplicator;
    private final ProxyCommandSender sender;

    GrimCommandListener(Logger logger, ProxyPrefix prefix, Deduplicator deduplicator, ProxyCommandSender sender) {
        this.logger = logger;
        this.prefix = prefix;
        this.deduplicator = deduplicator;
        this.sender = sender;
    }

    /** @return whether Grim should skip running the command on this server */
    @Override
    public boolean onCommandExecute(@NotNull GrimUser user, @NotNull AbstractCheck check, @NotNull Supplier<String> verbose,
                                    @NotNull String grimCommand, boolean currentlyCancelled) {
        if (currentlyCancelled) {
            return true;
        }
        Optional<String> proxyCommand = prefix.strip(grimCommand);
        if (proxyCommand.isEmpty()) {
            return false;
        }

        // From here on the command is always cancelled: a prefixed command never runs on this server.
        String command = proxyCommand.get();
        if (command.isEmpty()) {
            logger.warning("Ignored a Grim command with nothing after '" + prefix + "': " + grimCommand);
            return true;
        }

        UUID player = user.getUniqueId();
        if (deduplicator.firstSeen(player + " " + command)) {
            sender.send(command, player);
        }
        return true;
    }
}
