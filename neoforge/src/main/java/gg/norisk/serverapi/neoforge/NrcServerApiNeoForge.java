package gg.norisk.serverapi.neoforge;

import gg.norisk.serverapi.NoRiskServerApi;
import gg.norisk.serverapi.neoforge.internal.NeoForgePlatform;
import gg.norisk.serverapi.neoforge.internal.NoRiskNeoForgeApiImpl;
import gg.norisk.serverapi.neoforge.internal.listener.PayloadListener;
import gg.norisk.serverapi.neoforge.internal.listener.PlayerListener;
import lombok.Getter;
import lombok.experimental.Accessors;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;

@Mod(value = "nrc_server_api", dist = Dist.DEDICATED_SERVER)
@Getter
@Accessors(fluent = true)
public final class NrcServerApiNeoForge {

    private final NoRiskServerApi coreApi;
    private final NoRiskNeoForgeApi api;

    public NrcServerApiNeoForge(IEventBus modBus) {
        coreApi = NoRiskServerApi.create(new NeoForgePlatform());
        api = NoRiskNeoForgeApiImpl.create(coreApi);
        modBus.register(new PayloadListener(coreApi));
        NeoForge.EVENT_BUS.register(new PlayerListener(coreApi));
    }
}
