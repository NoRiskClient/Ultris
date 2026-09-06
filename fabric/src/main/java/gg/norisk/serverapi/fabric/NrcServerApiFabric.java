package gg.norisk.serverapi.fabric;

import gg.norisk.serverapi.NoRiskServerApi;
import gg.norisk.serverapi.fabric.internal.FabricPlatform;
import gg.norisk.serverapi.fabric.internal.NoRiskFabricApiImpl;
import gg.norisk.serverapi.fabric.internal.RawPayload;
import gg.norisk.serverapi.fabric.internal.listener.FabricListeners;
import lombok.Getter;
import lombok.experimental.Accessors;
import net.fabricmc.api.DedicatedServerModInitializer;

@Getter
@Accessors(fluent = true)
public final class NrcServerApiFabric implements DedicatedServerModInitializer {

    private NoRiskServerApi coreApi;
    private NoRiskFabricApi api;

    @Override
    public void onInitializeServer() {
        RawPayload.registerTypes();
        FabricPlatform platform = new FabricPlatform();
        coreApi = NoRiskServerApi.create(platform);
        api = NoRiskFabricApiImpl.create(coreApi, platform::server);
        FabricListeners.register(coreApi, platform);
    }
}
