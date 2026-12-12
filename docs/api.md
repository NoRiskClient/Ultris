# Core API

Package `gg.norisk.ultris`. Works the same on every platform and deals in UUIDs only. For a plugin on one platform, the [Platform APIs](platform-apis.md) are usually the better entry point. Both layers share the same sessions.

## `UltrisApi`

The core engine. One instance per server process, created by the adapter.

| Method | Description |
|---|---|
| `static UltrisApi get()` | The running instance. Throws `IllegalStateException` when no adapter is loaded. |
| `static UltrisApi create(Platform)` | Creates the engine. Called once by the adapter, never by plugins. |
| `CompletableFuture<Optional<NrcPlayer>> getNrcPlayer(UUID)` | Session lookup. Waits up to 10 s for the handshake. |
| `CompletableFuture<Boolean> isNrcPlayer(UUID)` | Whether the player has an accepted session. Same 10 s wait. |
| `<T extends Packet> void onPacket(Class<T>, BiConsumer<NrcPlayer, T>)` | Handles incoming packets of one type. Not called for replies that matched a pending request. |

Handler exceptions are caught and logged. One failing handler never breaks another.

**Adapter hooks.** Called by adapters only, never by plugins:

| Method | When |
|---|---|
| `handleChannelRegistered(UUID)` | The client registered `ultris:nrc`. Core sends `handshake`. |
| `handleMessage(UUID, byte[])` | A raw plugin message arrived on the channel. |
| `handleQuit(UUID)` | The player disconnected. |

Constants (`CHANNEL`, `PROTOCOL_VERSION`, …) are listed in [Protocol](protocol.md#versioning).

## `NrcPlayer`

One accepted session.

| Method | Description |
|---|---|
| `UUID uuid()` | Player id. |
| `HandshakeResponsePacket handshake()` | Client version, Minecraft version, loader. |
| `int protocolVersion()` | Protocol negotiated for this session. |
| `boolean hasNrcPlus()` | Player has NoRisk Client+, from the handshake. |
| `CompletableFuture<List<InstalledMod>> mods()` | Sends `installed_mods`, completes with the reply. |
| `void send(Packet)` | Fire and forget. |
| `<R extends Packet> CompletableFuture<R> request(Packet, Class<R>)` | Sends with a request id, completes with the reply. Fails with `TimeoutException` after 30 s, or `IllegalStateException` when the reply has another type. |

```java
UltrisApi api = UltrisApi.get();

api.getNrcPlayer(uuid).thenAccept(opt -> opt.ifPresent(player -> {
    HandshakeResponsePacket meta = player.handshake();
    log.info(player.uuid() + " joined with NRC " + meta.clientVersion() + " on " + meta.loader());
    player.send(new GamemodePacket("Lobby"));
}));

api.onPacket(InputbarResponsePacket.class, (player, response) -> {
    if (!response.canceled()) log.info(player.uuid() + " typed " + response.input());
});
```

## Packets

| Type | Role |
|---|---|
| `Packet` | Marker interface. Every packet is a record implementing it. |
| `@NrcPacket` | Annotation on the record. Without an argument the wire id comes from the class name (`ModuleDeactivatePacket` → `module_deactivate`). `@NrcPacket("myplugin:party_invite")` sets it. |
| `PacketRegistry.register(Class)` | Binds an annotated record to its id. Built-ins are registered on class load. |
| `PacketRegistry.register(String, Class)` | Binds an explicit id. |
| `PacketCodec.encode(String requestId, Packet)` / `decode(byte[])` | MessagePack in and out. Only adapters and tests need these. |

See [Packets](packets.md) for every packet and [custom packets](packets.md#registering-your-own-packets).

## `Platform`

The one method an adapter implements so core can reach a client. Everything inbound uses the adapter hooks above. See [Adding a Platform](adding-a-platform.md).

```java
public interface Platform {
    void send(UUID player, byte[] data);
}
```

## Threading

Handlers run on the thread that delivered the plugin message. `request(...)` futures complete on the thread that delivered the reply.

| Platform | Thread |
|---|---|
| Bukkit | main server thread |
| Fabric, NeoForge, Forge | server thread |
| Velocity | event executor |
| BungeeCord | netty I/O thread |

On proxies, hop to the scheduler before touching player or server state.
