package gg.norisk.serverapi.forge;

import gg.norisk.serverapi.UltrisApi;
import gg.norisk.serverapi.forge.internal.ForgeChannel;
import gg.norisk.serverapi.forge.internal.ForgePlatform;
import gg.norisk.serverapi.forge.internal.UltrisForgeApiImpl;
import gg.norisk.serverapi.forge.internal.listener.PlayerListener;
import lombok.Getter;
import lombok.experimental.Accessors;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraftforge.network.Channel;

@Mod("ultris")
@Getter
@Accessors(fluent = true)
public final class UltrisForge {

    private final UltrisApi coreApi;
    private final UltrisForgeApi api;

    public UltrisForge() {
        Channel<CustomPacketPayload> channel = ForgeChannel.create(this::coreApi);
        coreApi = UltrisApi.create(new ForgePlatform(channel));
        api = UltrisForgeApiImpl.create(coreApi);
        MinecraftForge.EVENT_BUS.register(new PlayerListener(coreApi, channel));
    }
}
