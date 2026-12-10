package gg.norisk.ultris.velocity.internal;

import com.velocitypowered.api.proxy.ProxyServer;
import com.velocitypowered.api.proxy.messages.ChannelIdentifier;
import gg.norisk.ultris.Platform;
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
