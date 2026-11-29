package tech.nicecraftz.velocity;

import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.connection.PluginMessageEvent;
import com.velocitypowered.api.proxy.ProxyServer;
import com.velocitypowered.api.proxy.ServerConnection;
import com.velocitypowered.api.proxy.messages.MinecraftChannelIdentifier;
import org.slf4j.Logger;
import tech.nicecraftz.common.BridgeProtocol;
import tech.nicecraftz.common.CommandAllowlist;
import tech.nicecraftz.common.IncomingCommand;

final class VelocityMessageListener {
    static final MinecraftChannelIdentifier CHANNEL = MinecraftChannelIdentifier.from(BridgeProtocol.CHANNEL);

    private final ProxyServer proxyServer;
    private final Logger logger;
    private final CommandAllowlist allowlist;

    VelocityMessageListener(ProxyServer proxyServer, Logger logger, CommandAllowlist allowlist) {
        this.proxyServer = proxyServer;
        this.logger = logger;
        this.allowlist = allowlist;
    }

    @Subscribe
    public void onPluginMessage(PluginMessageEvent event) {
        if (!CHANNEL.equals(event.getIdentifier())) {
            return;
        }
        // Handled here: don't pass it on to the player's client (or, if a client sent it, to the backend).
        event.setResult(PluginMessageEvent.ForwardResult.handled());

        // Only backend servers may send commands; anything a player's client sends is refused.
        if (!(event.getSource() instanceof ServerConnection connection)) {
            // Debug level only: a modified client could send these in a loop to flood the log.
            logger.debug("Refused a GrimBridge message that didn't come from a backend server (source: {}).", event.getSource());
            return;
        }
        String origin = connection.getServerInfo().getName();

        switch (IncomingCommand.evaluate(event.getData(), allowlist)) {
            case IncomingCommand.Accepted(String command) -> {
                logger.info("Running command from server '{}': {}", origin, command);
                proxyServer.getCommandManager()
                        .executeAsync(proxyServer.getConsoleCommandSource(), command)
                        .whenComplete((found, error) -> {
                            if (error != null) {
                                logger.warn("Command from server '{}' failed: {}", origin, command, error);
                            } else if (!found) {
                                logger.warn("The proxy doesn't know the command sent by server '{}': {}", origin, command);
                            }
                        });
            }
            case IncomingCommand.Rejected(String command) -> logger.warn("Refused command from server '{}' because it isn't in {}: {}",
                    origin, CommandAllowlist.FILE_NAME, command);
            case IncomingCommand.Malformed(String reason) -> logger.warn("Refused a message from server '{}': {}", origin, reason);
        }
    }
}
