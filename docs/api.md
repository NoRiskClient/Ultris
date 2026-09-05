# Java API

Everything public lives in `gg.norisk.serverapi`.

## `NoRiskServerApi`

Singleton created by the platform plugin.

| Method | Description |
|---|---|
| `static NoRiskServerApi get()` | The instance. Throws `IllegalStateException` if no platform plugin is loaded. |
| `Optional<NrcPlayer> player(UUID)` | Player that finished the handshake. |
| `boolean isNrcPlayer(UUID)` | Shortcut for `player(uuid).isPresent()`. |
| `Collection<NrcPlayer> players()` | Unmodifiable live view. |
| `<T extends Packet> void on(Class<T>, BiConsumer<NrcPlayer, T>)` | Handle incoming packets of a type. Not called for responses that matched a pending request. |
| `void onJoin(Consumer<NrcPlayer>)` | Handshake accepted. |
| `void onQuit(Consumer<NrcPlayer>)` | Player left. |

Platform hooks (called by the platform module, not by you):

| Method | When |
|---|---|
| `handleChannelRegistered(UUID)` | client registered `nrc:server_api` → sends `handshake` |
| `handleMessage(UUID, byte[])` | plugin message arrived |
| `handleQuit(UUID)` | player disconnected |

Handler exceptions are caught and logged as warnings so one broken listener cannot break the rest.

## `NrcPlayer`

| Method | Description |
|---|---|
| `UUID uuid()` | |
| `HandshakeResponsePacket handshake()` | Client metadata (version, MC version, loader). |
| `void send(Packet)` | Fire and forget. |
| `<R extends Packet> CompletableFuture<R> request(Packet, Class<R>)` | Send with a request id, complete with the reply. Fails with `TimeoutException` after 30 s or `IllegalStateException` on a reply of the wrong class. |

## `Packet`, `PacketRegistry`, `PacketCodec`

- `Packet`: marker interface. Implement it with a record.
- `PacketRegistry.register(String type, Class<? extends Packet>)`: bind a wire id. Built-ins are registered on class load.
- `PacketCodec.encode(String id, Packet)` / `decode(byte[])`: MessagePack in and out. You only need these when writing a platform adapter or a test.

## `Platform`

The adapter a platform module implements. Two methods:

```java
public interface Platform {
    void send(UUID player, byte[] data);
    void warn(String message);
}
```

See [Platforms](platforms.md#adding-a-platform).

## Full example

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
