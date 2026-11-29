package tech.nicecraftz.spigot;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerRegisterChannelEvent;
import tech.nicecraftz.common.BridgeProtocol;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.UUID;

/**
 * Sends commands to the proxy. Plugin messages travel over a player's connection, so any player connected
 * through a GrimBridge proxy can carry them, not only the punished one. Commands that can't be sent yet
 * (nobody suitable is online) are queued and sent as soon as someone connects.
 * <p>
 * All state is only touched on the server thread.
 */
final class ProxyCommandSender implements Listener {
    private static final int MAX_QUEUED_COMMANDS = 100;

    private final GrimBridge plugin;
    private final Deque<String> queued = new ArrayDeque<>();

    ProxyCommandSender(GrimBridge plugin) {
        this.plugin = plugin;
    }

    /**
     * @param preferredCarrier the player to send through if they're still connected, usually the punished one
     */
    void send(String command, UUID preferredCarrier) {
        if (!Bukkit.isPrimaryThread()) {
            Bukkit.getScheduler().runTask(plugin, () -> send(command, preferredCarrier));
            return;
        }

        Player carrier = findCarrier(preferredCarrier);
        if (carrier == null) {
            queue(command);
            return;
        }
        sendThrough(carrier, command);
    }

    @EventHandler
    public void onRegisterChannel(PlayerRegisterChannelEvent event) {
        if (!BridgeProtocol.CHANNEL.equals(event.getChannel())) {
            return;
        }
        Player player = event.getPlayer();
        // Send on the next server tick: the registration has finished by then, and the queue is only used on that thread.
        Bukkit.getScheduler().runTask(plugin, () -> {
            if (queued.isEmpty() || !canCarry(player)) {
                return;
            }
            plugin.getLogger().info("Sending " + queued.size() + " queued command(s) to the proxy.");
            while (!queued.isEmpty()) {
                sendThrough(player, queued.poll());
            }
        });
    }

    void warnAboutUnsentCommands() {
        if (!queued.isEmpty()) {
            plugin.getLogger().warning(queued.size() + " queued proxy command(s) were never sent: " + queued);
        }
    }

    private void sendThrough(Player carrier, String command) {
        carrier.sendPluginMessage(plugin, BridgeProtocol.CHANNEL, BridgeProtocol.encode(command));
        plugin.getLogger().info("Sent to proxy: " + command);
    }

    private void queue(String command) {
        if (queued.size() >= MAX_QUEUED_COMMANDS) {
            plugin.getLogger().warning("Proxy command queue is full, dropping the oldest: " + queued.poll());
        }
        queued.add(command);
        plugin.getLogger().warning("Nobody connected through a GrimBridge proxy is online, so this command is queued"
                + " until someone joins: " + command);
    }

    private static Player findCarrier(UUID preferred) {
        Player player = Bukkit.getPlayer(preferred);
        if (canCarry(player)) {
            return player;
        }
        for (Player online : Bukkit.getOnlinePlayers()) {
            if (canCarry(online)) {
                return online;
            }
        }
        return null;
    }

    // The server only sends plugin messages on channels the other side registered, and the proxy registers
    // the GrimBridge channel on every player connection it routes.
    private static boolean canCarry(Player player) {
        return player != null && player.isOnline() && player.getListeningPluginChannels().contains(BridgeProtocol.CHANNEL);
    }
}
