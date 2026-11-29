package tech.nicecraftz.bungee;

import net.md_5.bungee.api.plugin.Plugin;
import tech.nicecraftz.common.BridgeProtocol;
import tech.nicecraftz.common.CommandAllowlist;

import java.io.IOException;
import java.util.logging.Level;

public final class GrimBridge extends Plugin {
    private boolean channelRegistered;

    @Override
    public void onEnable() {
        CommandAllowlist allowlist;
        try {
            allowlist = CommandAllowlist.load(getDataFolder().toPath());
        } catch (IOException e) {
            getLogger().log(Level.SEVERE, "Couldn't load " + CommandAllowlist.FILE_NAME + ", GrimBridge won't accept commands.", e);
            return;
        }
        if (allowlist.allowsEverything()) {
            getLogger().warning(CommandAllowlist.FILE_NAME + " allows every command: any backend server can run any proxy console command.");
        } else {
            getLogger().info("Loaded " + allowlist.size() + " allowed command(s) from " + CommandAllowlist.FILE_NAME + ".");
        }

        getProxy().registerChannel(BridgeProtocol.CHANNEL);
        channelRegistered = true;
        getProxy().getPluginManager().registerListener(this, new BungeeMessageListener(this, allowlist));
    }

    @Override
    public void onDisable() {
        if (channelRegistered) {
            getProxy().unregisterChannel(BridgeProtocol.CHANNEL);
        }
    }
}
