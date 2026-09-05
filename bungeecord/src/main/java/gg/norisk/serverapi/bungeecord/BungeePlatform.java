package gg.norisk.serverapi.bungeecord;

import gg.norisk.serverapi.NoRiskServerApi;
import gg.norisk.serverapi.Platform;
import net.md_5.bungee.api.ProxyServer;
import net.md_5.bungee.api.connection.ProxiedPlayer;

import java.util.UUID;
import java.util.logging.Logger;

public final class BungeePlatform implements Platform {
    private final Logger logger;

    public BungeePlatform(Logger logger) {
        this.logger = logger;
    }

    @Override
    public void send(UUID uuid, byte[] data) {
        ProxiedPlayer player = ProxyServer.getInstance().getPlayer(uuid);
        if (player != null) {
            player.sendData(NoRiskServerApi.CHANNEL, data);
        }
    }

    @Override
    public void warn(String message) {
        logger.warning(message);
    }
}
