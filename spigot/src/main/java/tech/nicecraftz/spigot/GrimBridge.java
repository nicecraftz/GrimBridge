package tech.nicecraftz.spigot;

import ac.grim.grimac.api.GrimAbstractAPI;
import ac.grim.grimac.api.event.events.CommandExecuteEvent;
import ac.grim.grimac.api.plugin.GrimPlugin;
import org.bukkit.plugin.PluginManager;
import org.bukkit.plugin.RegisteredServiceProvider;
import org.bukkit.plugin.java.JavaPlugin;
import tech.nicecraftz.common.BridgeProtocol;
import tech.nicecraftz.common.Deduplicator;
import tech.nicecraftz.common.ProxyPrefix;

import java.time.Duration;

public final class GrimBridge extends JavaPlugin {
    private GrimAbstractAPI grimApi;
    private GrimPlugin grimPlugin;
    private ProxyCommandSender proxyCommandSender;

    @Override
    public void onEnable() {
        PluginManager pluginManager = getServer().getPluginManager();
        RegisteredServiceProvider<GrimAbstractAPI> registration = getServer().getServicesManager().getRegistration(GrimAbstractAPI.class);
        if (registration == null) {
            getLogger().severe("Grim Anticheat's API isn't available, so GrimBridge can't start.");
            pluginManager.disablePlugin(this);
            return;
        }

        saveDefaultConfig();
        ProxyPrefix prefix;
        try {
            prefix = new ProxyPrefix(getConfig().getString("prefix", "proxy:"));
        } catch (IllegalArgumentException e) {
            getLogger().severe("Invalid 'prefix' in config.yml: " + e.getMessage());
            pluginManager.disablePlugin(this);
            return;
        }
        long windowSeconds = Math.max(0, getConfig().getLong("duplicate-window-seconds", 10));

        getServer().getMessenger().registerOutgoingPluginChannel(this, BridgeProtocol.CHANNEL);
        proxyCommandSender = new ProxyCommandSender(this);
        pluginManager.registerEvents(proxyCommandSender, this);

        grimApi = registration.getProvider();
        grimPlugin = grimApi.getGrimPlugin(this);
        GrimCommandListener listener = new GrimCommandListener(
                getLogger(), prefix, new Deduplicator(Duration.ofSeconds(windowSeconds)), proxyCommandSender);
        grimApi.getEventBus().get(CommandExecuteEvent.class).onCommandExecuteSupplier(grimPlugin, listener);
    }

    @Override
    public void onDisable() {
        if (grimApi != null) {
            grimApi.getEventBus().unregisterAllListeners(grimPlugin);
        }
        if (proxyCommandSender != null) {
            proxyCommandSender.warnAboutUnsentCommands();
        }
        getServer().getMessenger().unregisterOutgoingPluginChannel(this);
    }
}
