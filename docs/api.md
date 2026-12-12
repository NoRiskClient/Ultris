# Core API

Everything in this page lives in `gg.norisk.ultris` and works the same on every platform. It deals in UUIDs only. If you write a plugin for one specific platform, the [Platform APIs](platform-apis.md) wrap the same calls with native player types and are usually the better entry point.

## Which API to pick

| You are writing | Use | Player type |
|---|---|---|
| A Paper / Spigot plugin | `UltrisBukkitApi` | `NrcBukkitPlayer` wrapping `org.bukkit.entity.Player` |
| A Velocity plugin | `UltrisVelocityApi` | `NrcVelocityPlayer` wrapping `com.velocitypowered.api.proxy.Player` |
| A BungeeCord plugin | `UltrisBungeeApi` | `NrcBungeePlayer` wrapping `ProxiedPlayer` |
| A Fabric mod | `UltrisFabricApi` | `NrcFabricPlayer` wrapping `ServerPlayer` |
| A NeoForge mod | `UltrisNeoForgeApi` | `NrcNeoForgePlayer` wrapping `ServerPlayer` |
| A Forge mod | `UltrisForgeApi` | `NrcForgePlayer` wrapping `ServerPlayer` |
| Shared code across platforms, tests, tooling | `UltrisApi` | `NrcPlayer`, UUID based |

Both layers see the same sessions. A player found through `UltrisBukkitApi` is the same session `UltrisApi.get().getNrc(uuid)` returns.

## `UltrisApi`

The core engine. One instance per server process, created by the platform adapter.

| Method | Description |
|---|---|
| `static UltrisApi get()` | The running instance. Throws `IllegalStateException` when no platform adapter is loaded. |
| `static UltrisApi create(Platform)` | Creates the engine. Called once by the platform adapter, never by plugins. |
| `CompletableFuture<Optional<NrcPlayer>> getNrc(UUID)` | Session lookup by id (completes within 10 s). |
| `CompletableFuture<Boolean> isNrc(UUID)` | Whether that player has an accepted session (completes within 10 s). |
| `<T extends Packet> void on(Class<T>, BiConsumer<NrcPlayer, T>)` | Handle incoming packets of one type. Not called for replies that matched a pending request. |

Handler exceptions are caught and logged, one failing listener never breaks another.

### Adapter hooks

Called by platform adapters only. Plugins never call these.

| Method | When |
|---|---|
| `handleChannelRegistered(UUID)` | The client registered `ultris:nrc`, the server sends `handshake`. |
| `handleMessage(UUID, byte[])` | Raw plugin message arrived on the channel. |
| `handleQuit(UUID)` | Player disconnected. |

### Constants

| Constant | Value |
|---|---|
| `CHANNEL` | `ultris:nrc` |
| `PROTOCOL_VERSION` | `1` |
| `SUPPORTED_PROTOCOL_VERSIONS` | `[1]` |
| `API_VERSION` | `1.0.0` |
| `REQUEST_TIMEOUT_SECONDS` | `30` |

## `NrcPlayer`

One accepted session.

| Method | Description |
|---|---|
| `UUID uuid()` | Player id. |
| `HandshakeResponsePacket handshake()` | Client version, Minecraft version, mod loader. |
| `int protocolVersion()` | Protocol negotiated for this session. |
| `boolean hasNrcPlus()` | Whether the player has NoRisk Client+, from the handshake. |
| `CompletableFuture<List<InstalledMod>> mods()` | Requests the loaded mods with `installed_mods`, completes with the `installed_mods_response`. |
| `void send(Packet)` | Fire and forget. |
| `<R extends Packet> CompletableFuture<R> request(Packet, Class<R>)` | Sends with a request id and completes with the reply. Fails with `TimeoutException` after 30 s, or `IllegalStateException` when the reply has another type. |

## Packets

- `Packet`: marker interface. Every packet is a Java record implementing it.
- `@NrcPacket`: annotation on the record. Without arguments the wire id is derived from the class name (`ModuleDeactivatePacket` becomes `module_deactivate`). Pass `@NrcPacket("myplugin:party_invite")` to set it explicitly.
- `PacketRegistry.register(Class)`: binds an annotated record to its wire id. Built-in packets are registered on class load.
- `PacketRegistry.register(String, Class)`: binds an explicit id.
- `PacketCodec.encode(String requestId, Packet)` / `decode(byte[])`: MessagePack in and out. Only adapters and tests need these.
- `java.awt.Color` fields serialize as `{r, g, b}`, `Coordinates` as `{x, y, z}`.

```java
@NrcPacket("myplugin:party_invite")
public record PartyInvitePacket(String from, UUID partyId) implements Packet {}

PacketRegistry.register(PartyInvitePacket.class);
```

The full packet reference is in [Packets](packets.md).

## `Platform`

The single method an adapter implements so core can talk back to a client:

```java
public interface Platform {
    void send(UUID player, byte[] data);
}
```

Everything inbound flows through the three adapter hooks above. See [Adding a Platform](adding-a-platform.md).

## Threading

Handlers run on the thread that delivered the plugin message. Futures from `request(...)` complete on the thread that delivered the reply.

| Platform | Thread |
|---|---|
| Bukkit | main server thread |
| Fabric, NeoForge, Forge | server thread |
| Velocity | event executor |
| BungeeCord | netty I/O thread |

On proxies, hop to the scheduler before touching player or server state.

## Example with the core API

```java
UltrisApi api = UltrisApi.get();

api.getNrc(uuid).thenAccept(opt -> opt.ifPresent(player -> {
    HandshakeResponsePacket meta = player.handshake();
    log.info(player.uuid() + " joined with NRC " + meta.clientVersion() + " on " + meta.loader());
    player.send(new GamemodePacket("Lobby"));
}));

api.on(InputbarResponsePacket.class, (player, response) -> {
    if (!response.canceled()) log.info(player.uuid() + " typed " + response.input());
});
```
