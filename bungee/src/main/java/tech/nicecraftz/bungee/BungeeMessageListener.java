package tech.nicecraftz.bungee;

import net.md_5.bungee.api.CommandSender;
import net.md_5.bungee.api.connection.Server;
import net.md_5.bungee.api.event.PluginMessageEvent;
import net.md_5.bungee.api.plugin.Listener;
import net.md_5.bungee.event.EventHandler;
import tech.nicecraftz.common.BridgeProtocol;
import tech.nicecraftz.common.CommandAllowlist;
import tech.nicecraftz.common.IncomingCommand;

import java.util.logging.Level;
import java.util.logging.Logger;

final class BungeeMessageListener implements Listener {
    private final GrimBridge plugin;
    private final Logger logger;
    private final CommandAllowlist allowlist;

    BungeeMessageListener(GrimBridge plugin, CommandAllowlist allowlist) {
        this.plugin = plugin;
        this.logger = plugin.getLogger();
        this.allowlist = allowlist;
    }

    @EventHandler
    public void onPluginMessage(PluginMessageEvent event) {
        if (!BridgeProtocol.CHANNEL.equals(event.getTag())) {
            return;
        }
        // Handled here: don't pass it on to the player's client (or, if a client sent it, to the backend).
        event.setCancelled(true);

        // Only backend servers may send commands; anything a player's client sends is refused.
        if (!(event.getSender() instanceof Server server)) {
            // Debug level only: a modified client could send these in a loop to flood the log.
            logger.fine("Refused a GrimBridge message that didn't come from a backend server (sender: " + event.getSender() + ").");
            return;
        }
        String origin = server.getInfo().getName();

        switch (IncomingCommand.evaluate(event.getData(), allowlist)) {
            case IncomingCommand.Accepted(String command) -> {
                logger.info("Running command from server '" + origin + "': " + command);
                // Off the network thread: punishment plugins often do blocking database work.
                plugin.getProxy().getScheduler().runAsync(plugin, () -> dispatch(origin, command));
            }
            case IncomingCommand.Rejected(String command) -> logger.warning("Refused command from server '" + origin
                    + "' because it isn't in " + CommandAllowlist.FILE_NAME + ": " + command);
            case IncomingCommand.Malformed(String reason) -> logger.warning("Refused a message from server '" + origin + "': " + reason);
        }
    }

    private void dispatch(String origin, String command) {
        CommandSender console = plugin.getProxy().getConsole();
        try {
            if (!plugin.getProxy().getPluginManager().dispatchCommand(console, command)) {
                logger.warning("The proxy doesn't know the command sent by server '" + origin + "': " + command);
            }
        } catch (RuntimeException e) {
            logger.log(Level.WARNING, "Command from server '" + origin + "' failed: " + command, e);
        }
    }
}
