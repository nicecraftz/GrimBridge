package tech.nicecraftz.spigot;

import lombok.Getter;
import org.bukkit.Bukkit;
import org.bukkit.plugin.PluginManager;
import org.bukkit.plugin.RegisteredServiceProvider;
import org.bukkit.plugin.java.JavaPlugin;
import tech.nicecraftz.common.Messager;
import tech.nicecraftz.spigot.listener.GrimAPIListener;

@Getter
public final class GrimBridge extends JavaPlugin {
    @Getter
    private static GrimBridge instance;
    // store GrimAbstractAPI provider as Object to avoid compile-time dependency on its package name
    private Object grimAbstractAPI;

    @Override
    public void onEnable() {
        instance = this;

        PluginManager pluginManager = getServer().getPluginManager();

        RegisteredServiceProvider<?> rsp = null;
        // try known API class names in order
        String[] candidates = new String[] {
                "ac.grim.grimac.api.GrimAbstractAPI",
                "ac.grim.grimac.GrimAbstractAPI"
        };

        Class<?> apiClass = null;
        for (String name : candidates) {
            try {
                apiClass = Class.forName(name);
                //noinspection unchecked - using raw class object to query services manager
                rsp = Bukkit.getServicesManager().getRegistration((Class) apiClass);
                if (rsp != null) break;
            } catch (ClassNotFoundException ignore) {
                // try next candidate
            }
        }

        if (rsp == null) {
            getLogger().severe("Couldn't load the plugin because Grim Anticheat (GrimAPI) is missing or not providing the service.");
            pluginManager.disablePlugin(this);
            return;
        }

        // store provider instance (will be of the GrimAbstractAPI type at runtime)
        grimAbstractAPI = rsp.getProvider();

        getServer().getMessenger().registerOutgoingPluginChannel(this, Messager.PLUGIN_CHANNEL);
        pluginManager.registerEvents(new GrimAPIListener(), this);
    }

    @Override
    public void onDisable() {
        getServer().getMessenger().unregisterOutgoingPluginChannel(this);
    }
}
