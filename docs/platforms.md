# Platforms

Every platform module is a single class of roughly 60 lines. It does four things:

1. Registers the `nrc:server_api` plugin channel.
2. Calls `NoRiskServerApi.init(this)` with itself as the `Platform` adapter.
3. Forwards three events into the core: channel registered, message received, player quit.
4. Implements `send(UUID, byte[])` and `warn(String)`.

| Module | Class | Channel-register hook | Message hook | Quit hook |
|---|---|---|---|---|
| bukkit | `NrcServerApiBukkit` | `PlayerRegisterChannelEvent` | `PluginMessageListener` | `PlayerQuitEvent` |
| velocity | `NrcServerApiVelocity` | `PlayerChannelRegisterEvent` | `PluginMessageEvent` | `DisconnectEvent` |
| bungeecord | `NrcServerApiBungee` | `PluginMessageEvent` tag `minecraft:register` / `REGISTER` | `PluginMessageEvent` | `PlayerDisconnectEvent` |
| fabric | `NrcServerApiFabric` | `S2CPlayChannelEvents.REGISTER` | `ServerPlayNetworking.registerGlobalReceiver` | `ServerPlayConnectionEvents.DISCONNECT` |

## Bukkit (Paper, Spigot, Purpur, …)

- Plugin name `NoRiskClientServerAPI`, `api-version: 1.13`, so it loads on every modern Bukkit fork.
- Bukkit only delivers `sendPluginMessage` to clients that registered the channel, which is why the handshake starts on `PlayerRegisterChannelEvent` and not on join.
- Messages arrive on the main thread.

## Velocity

- Plugin id `nrc-server-api`.
- Client messages are **not** marked handled, so a backend running the Bukkit module still receives them. Run the module on the proxy *or* on the backends, not both, unless you want two handshakes.

## BungeeCord / Waterfall

- Handles both the modern `minecraft:register` tag and the legacy `REGISTER` tag used by 1.12 and older clients.
- Messages arrive on netty threads.

## Fabric

- Dedicated server only, Fabric API required, Minecraft 1.21.11+.
- Wraps raw bytes in a `RawPayload` `CustomPacketPayload` and registers it for both directions with `PayloadTypeRegistry`.
- Messages arrive on the server thread.

## Adding a platform

Forge, NeoForge, Sponge, Minestom… same recipe. Depend on `core`, implement `Platform`, wire the three hooks:

```java
public final class NrcServerApiForge implements Platform {

    private final NoRiskServerApi api = NoRiskServerApi.init(this);

    @Override
    public void send(UUID uuid, byte[] data) {
        ServerPlayer player = server.getPlayerList().getPlayer(uuid);
        if (player != null) player.connection.send(new ClientboundCustomPayloadPacket(new RawPayload(data)));
    }

    @Override
    public void warn(String message) { LOGGER.warn(message); }

    void onChannelRegistered(UUID uuid) { api.handleChannelRegistered(uuid); }
    void onMessage(UUID uuid, byte[] data) { api.handleMessage(uuid, data); }
    void onQuit(UUID uuid) { api.handleQuit(uuid); }
}
```

Shade `core` plus its MessagePack/Jackson dependencies into the platform jar and relocate the libraries (`gg.norisk.serverapi.libs.*`) as the existing modules do, so third-party plugins never need to ship them.
