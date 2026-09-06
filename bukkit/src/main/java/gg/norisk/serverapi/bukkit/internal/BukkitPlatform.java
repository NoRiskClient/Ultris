package gg.norisk.serverapi.bukkit.internal;

import gg.norisk.serverapi.NoRiskServerApi;
import gg.norisk.serverapi.Platform;
import lombok.RequiredArgsConstructor;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

import java.util.UUID;

@RequiredArgsConstructor
public final class BukkitPlatform implements Platform {

    private final Plugin plugin;

    @Override
    public void send(UUID uuid, byte[] data) {
        if (uuid == null || data == null) {
            return;
        }
        Player player = plugin.getServer().getPlayer(uuid);
        if (player != null) {
            player.sendPluginMessage(plugin, NoRiskServerApi.CHANNEL, data);
        }
    }
}
