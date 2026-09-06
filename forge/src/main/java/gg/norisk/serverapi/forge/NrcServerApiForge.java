package gg.norisk.serverapi.forge;

import gg.norisk.serverapi.NoRiskServerApi;
import gg.norisk.serverapi.forge.internal.ForgeChannel;
import gg.norisk.serverapi.forge.internal.ForgePlatform;
import gg.norisk.serverapi.forge.internal.NoRiskForgeApiImpl;
import gg.norisk.serverapi.forge.internal.RawPayload;
import gg.norisk.serverapi.forge.internal.listener.PlayerListener;
import lombok.Getter;
import lombok.experimental.Accessors;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.network.Channel;

@Mod("nrc_server_api")
@Getter
@Accessors(fluent = true)
public final class NrcServerApiForge {

    private final NoRiskServerApi coreApi;
    private final NoRiskForgeApi api;

    public NrcServerApiForge() {
        Channel<RawPayload> channel = ForgeChannel.create(this::coreApi);
        coreApi = NoRiskServerApi.create(new ForgePlatform(channel));
        api = NoRiskForgeApiImpl.create(coreApi);
        MinecraftForge.EVENT_BUS.register(new PlayerListener(coreApi, channel));
    }
}
