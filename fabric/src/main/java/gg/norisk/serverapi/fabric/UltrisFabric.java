package gg.norisk.serverapi.fabric;

import gg.norisk.serverapi.UltrisApi;
import gg.norisk.serverapi.fabric.internal.FabricPlatform;
import gg.norisk.serverapi.fabric.internal.UltrisFabricApiImpl;
import gg.norisk.serverapi.fabric.internal.RawPayload;
import gg.norisk.serverapi.fabric.internal.listener.FabricListeners;
import lombok.Getter;
import lombok.experimental.Accessors;
import net.fabricmc.api.DedicatedServerModInitializer;

@Getter
@Accessors(fluent = true)
public final class UltrisFabric implements DedicatedServerModInitializer {

    private UltrisApi coreApi;
    private UltrisFabricApi api;

    @Override
    public void onInitializeServer() {
        RawPayload.registerTypes();
        FabricPlatform platform = new FabricPlatform();
        coreApi = UltrisApi.create(platform);
        api = UltrisFabricApiImpl.create(coreApi, platform::server);
        FabricListeners.register(coreApi, platform);
    }
}
