package gg.norisk.ultris.forge;

import gg.norisk.ultris.UltrisApi;
import gg.norisk.ultris.forge.internal.ForgePlatform;
import gg.norisk.ultris.forge.internal.UltrisForgeApiImpl;
import gg.norisk.ultris.forge.internal.listener.PlayerListener;
import lombok.Getter;
import lombok.experimental.Accessors;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.event.EventNetworkChannel;

@Mod("ultris")
@Getter
@Accessors(fluent = true)
public final class UltrisForge {

    private final UltrisApi coreApi;
    private final UltrisForgeApi api;

    public UltrisForge() {
        String version = String.valueOf(UltrisApi.PROTOCOL_VERSION);
        EventNetworkChannel channel = NetworkRegistry.newEventChannel(ForgePlatform.CHANNEL, () -> version,
                NetworkRegistry.acceptMissingOr(version), NetworkRegistry.acceptMissingOr(version));
        ForgePlatform platform = new ForgePlatform(channel);
        coreApi = UltrisApi.create(platform);
        api = UltrisForgeApiImpl.create(coreApi);
        channel.addListener(platform.receiver(coreApi));
        MinecraftForge.EVENT_BUS.register(new PlayerListener(coreApi, platform));
    }
}
