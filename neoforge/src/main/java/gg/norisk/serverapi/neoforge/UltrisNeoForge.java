package gg.norisk.serverapi.neoforge;

import gg.norisk.serverapi.UltrisApi;
import gg.norisk.serverapi.neoforge.internal.NeoForgePlatform;
import gg.norisk.serverapi.neoforge.internal.UltrisNeoForgeApiImpl;
import gg.norisk.serverapi.neoforge.internal.listener.PayloadListener;
import gg.norisk.serverapi.neoforge.internal.listener.PlayerListener;
import lombok.Getter;
import lombok.experimental.Accessors;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;

@Mod(value = "ultris", dist = Dist.DEDICATED_SERVER)
@Getter
@Accessors(fluent = true)
public final class UltrisNeoForge {

    private final UltrisApi coreApi;
    private final UltrisNeoForgeApi api;

    public UltrisNeoForge(IEventBus modBus) {
        coreApi = UltrisApi.create(new NeoForgePlatform());
        api = UltrisNeoForgeApiImpl.create(coreApi);
        modBus.register(new PayloadListener(coreApi));
        NeoForge.EVENT_BUS.register(new PlayerListener(coreApi));
    }
}
