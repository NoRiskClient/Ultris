# Java API

Core API classes live in `gg.norisk.serverapi`, and platform-specific developer facades live in their respective platform packages (e.g. `gg.norisk.serverapi.bungeecord`).

## `NoRiskServerApi`

Public core interface managing client sessions and packet routing.

| Method | Description |
|---|---|
| `static NoRiskServerApi get()` | The singleton instance. Throws `IllegalStateException` if no platform plugin is loaded. |
| `static NoRiskServerApi create(Platform)` | Factory method used by platform bootstrap modules to initialize the core engine. |
| `Optional<NrcPlayer> player(UUID)` | Active player session that completed the handshake. |
| `boolean isNrcPlayer(UUID)` | Checks if the player is connected and completed the handshake. |
| `Collection<NrcPlayer> players()` | Unmodifiable live view of all connected NoRisk Client players. |
| `<T extends Packet> void on(Class<T>, BiConsumer<NrcPlayer, T>)` | Handle incoming packets of a type. Not called for responses that matched a pending request. |
| `void onJoin(Consumer<NrcPlayer>)` | Fires when a player's handshake is accepted. |
| `void onQuit(Consumer<NrcPlayer>)` | Fires when a player disconnects. |

Platform hooks (called by platform adapters, not third-party plugins):

| Method | When |
|---|---|
| `handleChannelRegistered(UUID)` | Client registered `nrc:server_api` → triggers handshake exchange |
| `handleMessage(UUID, byte[])` | Plugin message arrived from the client |
| `handleQuit(UUID)` | Player disconnected from the proxy or server |

Handler exceptions are caught and logged automatically so a failing listener cannot disrupt other handlers or the connection.

## `NrcPlayer`

Core player session representation.

| Method | Description |
|---|---|
| `UUID uuid()` | Player unique identifier. |
| `HandshakeResponsePacket handshake()` | Client metadata (client version, Minecraft version, mod loader). |
| `int protocolVersion()` | Negotiated protocol version for this session. |
| `void send(Packet)` | Sends a packet to the client asynchronously. |
| `<R extends Packet> CompletableFuture<R> request(Packet, Class<R>)` | Sends a request packet and returns a future completing with the client's reply. Fails with `TimeoutException` after 30 seconds. |

---

## BungeeCord Developer API (`NoRiskBungeeApi`)

BungeeCord plugin developers can use `NoRiskBungeeApi` to work natively with BungeeCord `ProxiedPlayer` instances without needing raw UUID conversions.

### `NoRiskBungeeApi`

| Method | Description |
|---|---|
| `static NoRiskBungeeApi get()` | Singleton instance of the BungeeCord developer API facade. |
| `Optional<NrcBungeePlayer> player(ProxiedPlayer)` | Looks up the player wrapper by native `ProxiedPlayer`. |
| `Optional<NrcBungeePlayer> player(UUID)` | Looks up the player wrapper by UUID. |
| `boolean isNrcPlayer(ProxiedPlayer)` | Checks if the `ProxiedPlayer` is using NoRisk Client. |
| `boolean isNrcPlayer(UUID)` | Checks if the UUID corresponds to a connected NoRisk Client player. |
| `Collection<NrcBungeePlayer> players()` | Live collection of all active NoRisk Client players on the proxy. |
| `<T extends Packet> void on(Class<T>, BiConsumer<NrcBungeePlayer, T>)` | Registers a packet listener receiving `NrcBungeePlayer`. |
| `void onJoin(Consumer<NrcBungeePlayer>)` | Registers a join callback receiving `NrcBungeePlayer`. |
| `void onQuit(Consumer<NrcBungeePlayer>)` | Registers a quit callback receiving `NrcBungeePlayer`. |

### `NrcBungeePlayer`

Wraps the core `NrcPlayer` and bridges to BungeeCord's native API:

| Method | Description |
|---|---|
| `ProxiedPlayer player()` / `proxiedPlayer()` | Retrieves the underlying BungeeCord `ProxiedPlayer`. |
| `UUID uuid()` | Player unique identifier. |
| `HandshakeResponsePacket handshake()` | Client metadata from the handshake. |
| `int protocolVersion()` | Negotiated protocol version. |
| `void send(Packet)` | Sends a packet to the player. |
| `<R extends Packet> CompletableFuture<R> request(Packet, Class<R>)` | Sends a request packet and awaits typed response. |

---

## `Packet`, `PacketRegistry`, `PacketCodec`

- `Packet`: Marker interface implemented by Java records.
- `PacketRegistry.register(String type, Class<? extends Packet>)`: Binds a wire type identifier to a packet record class.
- `PacketCodec`: Version-aware MessagePack encoder and decoder.

## `Platform`

The outbound SPI implemented by platform adapters:

```java
public interface Platform {
    void send(UUID player, byte[] data);
}
```

Logging across core subsystems is handled directly via Log4j2 (`@Log4j2`).

## Examples

### BungeeCord Example

```java
public final class MyBungeePlugin extends Plugin {

    @Override
    public void onEnable() {
        NoRiskBungeeApi api = NoRiskBungeeApi.get();

        api.onJoin(player -> {
            ProxiedPlayer proxied = player.player();
            player.send(new ToastPacket(false, "Welcome", "Connected via " + proxied.getServer().getInfo().getName(), true, player.uuid(), ToastType.SUCCESS));
        });

        api.on(AckPacket.class, (player, ack) -> {
            getLogger().info(player.player().getName() + " acknowledged request");
        });
    }
}
```

### Bukkit Example

```java
public final class MyPlugin extends JavaPlugin {

    @Override
    public void onEnable() {
        NoRiskServerApi api = NoRiskServerApi.get();

        api.onJoin(player -> {
            player.send(new GamemodePacket("Lobby"));
            player.send(new ModuleDeactivatePacket(List.of(Module.FULL_BRIGHT)));
            player.send(new WheelPacket("Spawn", "/spawn"));
        });

        api.on(AckPacket.class, (player, ack) -> getLogger().info(player.uuid() + " acked"));

        getCommand("nick").setExecutor((sender, cmd, label, args) -> {
            api.player(((Player) sender).getUniqueId()).ifPresent(player ->
                player.request(new InputbarPacket("Nickname", "max 16 chars", 16), InputbarResponsePacket.class)
                      .thenAccept(r -> Bukkit.getScheduler().runTask(this, () -> applyNick(player.uuid(), r))));
            return true;
        });
    }
}
```
