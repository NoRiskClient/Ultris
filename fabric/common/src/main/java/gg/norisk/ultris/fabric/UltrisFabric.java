package gg.norisk.ultris.fabric;

import gg.norisk.ultris.UltrisApi;
import gg.norisk.ultris.fabric.internal.FabricPlatform;
import gg.norisk.ultris.fabric.internal.UltrisFabricApiImpl;
import gg.norisk.ultris.fabric.internal.FabricTransport;
import gg.norisk.ultris.fabric.internal.listener.FabricListeners;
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
        FabricPlatform platform = new FabricPlatform();
        coreApi = UltrisApi.create(platform);
        api = UltrisFabricApiImpl.create(coreApi, platform::server);
        FabricTransport.register(coreApi);
        FabricListeners.register(coreApi, platform);
    }
}
