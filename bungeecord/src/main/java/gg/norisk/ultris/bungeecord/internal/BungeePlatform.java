package gg.norisk.ultris.bungeecord.internal;

import gg.norisk.ultris.UltrisApi;
import gg.norisk.ultris.Platform;
import lombok.RequiredArgsConstructor;
import net.md_5.bungee.api.ProxyServer;
import net.md_5.bungee.api.connection.ProxiedPlayer;

import java.util.UUID;

@RequiredArgsConstructor
public final class BungeePlatform implements Platform {

    private final ProxyServer proxyServer;

    @Override
    public void send(UUID uuid, byte[] data) {
        if (uuid == null || data == null) {
            return;
        }
        ProxiedPlayer player = proxyServer.getPlayer(uuid);
        if (player != null) {
            player.sendData(UltrisApi.CHANNEL, data);
        }
    }
}
