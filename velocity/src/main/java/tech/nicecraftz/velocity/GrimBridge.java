package tech.nicecraftz.velocity;

import com.google.inject.Inject;
import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.proxy.ProxyInitializeEvent;
import com.velocitypowered.api.event.proxy.ProxyShutdownEvent;
import com.velocitypowered.api.plugin.Plugin;
import com.velocitypowered.api.plugin.annotation.DataDirectory;
import com.velocitypowered.api.proxy.ProxyServer;
import org.slf4j.Logger;
import tech.nicecraftz.common.BuildConstants;
import tech.nicecraftz.common.CommandAllowlist;

import java.io.IOException;
import java.nio.file.Path;

@Plugin(
        id = "grimbridge",
        name = "GrimBridge",
        version = BuildConstants.VERSION,
        description = "Runs Grim punishment commands sent by backend servers.",
        authors = {"nicecraftz"}
)
public final class GrimBridge {
    private final ProxyServer proxyServer;
    private final Logger logger;
    private final Path dataDirectory;
    private boolean channelRegistered;

    @Inject
    public GrimBridge(ProxyServer proxyServer, Logger logger, @DataDirectory Path dataDirectory) {
        this.proxyServer = proxyServer;
        this.logger = logger;
        this.dataDirectory = dataDirectory;
    }

    @Subscribe
    public void onProxyInitialization(ProxyInitializeEvent event) {
        CommandAllowlist allowlist;
        try {
            allowlist = CommandAllowlist.load(dataDirectory);
        } catch (IOException e) {
            logger.error("Couldn't load {}, GrimBridge won't accept commands.", CommandAllowlist.FILE_NAME, e);
            return;
        }
        if (allowlist.allowsEverything()) {
            logger.warn("{} allows every command: any backend server can run any proxy console command.", CommandAllowlist.FILE_NAME);
        } else {
            logger.info("Loaded {} allowed command(s) from {}.", allowlist.size(), CommandAllowlist.FILE_NAME);
        }

        proxyServer.getChannelRegistrar().register(VelocityMessageListener.CHANNEL);
        channelRegistered = true;
        proxyServer.getEventManager().register(this, new VelocityMessageListener(proxyServer, logger, allowlist));
    }

    @Subscribe
    public void onProxyShutdown(ProxyShutdownEvent event) {
        if (channelRegistered) {
            proxyServer.getChannelRegistrar().unregister(VelocityMessageListener.CHANNEL);
        }
    }
}
