package gg.norisk.serverapi.velocity.internal;

import com.velocitypowered.api.proxy.ProxyServer;
import com.velocitypowered.api.proxy.messages.ChannelIdentifier;
import gg.norisk.serverapi.Platform;
import lombok.RequiredArgsConstructor;

import java.util.UUID;

@RequiredArgsConstructor
public final class VelocityPlatform implements Platform {

    private final ProxyServer proxy;
    private final ChannelIdentifier channel;

    @Override
    public void send(UUID uuid, byte[] data) {
        if (uuid == null || data == null) {
            return;
        }
        proxy.getPlayer(uuid).ifPresent(player -> player.sendPluginMessage(channel, data));
    }
}
