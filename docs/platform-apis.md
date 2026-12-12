# Platform APIs

Every adapter ships an API that mirrors the [Core API](api.md) with the platform's own player type. Use `UltrisApi` only for code shared across platforms, tests and tooling.

| Platform | Package `gg.norisk.ultris.…` | Facade | Wrapper | `player()` returns |
|---|---|---|---|---|
| Bukkit, Paper, Spigot | `bukkit` | `UltrisBukkitApi` | `NrcBukkitPlayer` | `org.bukkit.entity.Player` via `Bukkit.getPlayer(uuid)` |
| Velocity | `velocity` | `UltrisVelocityApi` | `NrcVelocityPlayer` | `Optional<com.velocitypowered.api.proxy.Player>` via `ProxyServer.getPlayer(uuid)` |
| BungeeCord, Waterfall | `bungeecord` | `UltrisBungeeApi` | `NrcBungeePlayer` | `ProxiedPlayer` via `ProxyServer.getInstance().getPlayer(uuid)`, alias `proxiedPlayer()` |
| Fabric | `fabric` | `UltrisFabricApi` | `NrcFabricPlayer` | `ServerPlayer` from the running `MinecraftServer` |
| NeoForge | `neoforge` | `UltrisNeoForgeApi` | `NrcNeoForgePlayer` | `ServerPlayer` via `ServerLifecycleHooks.getCurrentServer()` |
| Forge | `forge` | `UltrisForgeApi` | `NrcForgePlayer` | `ServerPlayer` via `ServerLifecycleHooks.getCurrentServer()` |

`player()` is `null` (or empty on Velocity) once the player has left.

## Shared shape

**Facade** `Ultris<Platform>Api`:

| Method | Description |
|---|---|
| `static get()` | The running facade. Throws `IllegalStateException` when the adapter is not loaded. |
| `getNrc(<NativePlayer>)`, `getNrc(UUID)` | `CompletableFuture<Optional<Nrc<Platform>Player>>`. Waits up to 10 s for the handshake. |
| `isNrc(<NativePlayer>)`, `isNrc(UUID)` | `CompletableFuture<Boolean>`, whether the handshake was accepted. Same 10 s wait. |
| `<T extends Packet> on(Class<T>, BiConsumer<Nrc<Platform>Player, T>)` | Packet listener. |

**Wrapper** `Nrc<Platform>Player`: `player()`, `handle()` (the core `NrcPlayer`), `uuid()`, `handshake()`, `protocolVersion()`, `hasNrcPlus()`, `mods()`, `send(Packet)`, `request(Packet, Class<R>)`. All but `player()` and `handle()` delegate to [`NrcPlayer`](api.md#nrcplayer). Wrappers are value objects: two wrappers for the same UUID are equal.

Dependencies and load order: [Getting Started](getting-started.md). Threads: [Core API](api.md#threading).

## Bukkit

```java
public final class MyPlugin extends JavaPlugin {

    @Override
    public void onEnable() {
        UltrisBukkitApi api = UltrisBukkitApi.get();

        getCommand("nick").setExecutor((sender, command, label, args) -> {
            if (sender instanceof Player player) {
                api.getNrc(player).thenAccept(opt -> opt.ifPresent(nrc ->
                    nrc.request(new InputbarPacket("Nickname", "max 16 chars", 16), InputbarResponsePacket.class)
                       .thenAccept(reply -> getServer().getScheduler().runTask(this, () -> applyNick(nrc.player(), reply)))));
            }
            return true;
        });
    }
}
```

Handlers and replies run on the main thread. Keep the scheduler hop if you chain async work.

## Velocity

```java
@Plugin(id = "myplugin", dependencies = @Dependency(id = "ultris"))
public final class MyPlugin {

    @Subscribe
    public void onInit(ProxyInitializeEvent event) {
        UltrisVelocityApi api = UltrisVelocityApi.get();

        api.on(AckPacket.class, (nrc, ack) -> logger.info("{} acked", nrc.uuid()));
    }
}
```

Messages are not marked handled, so a backend adapter still sees them.

## BungeeCord

```java
public final class MyBungeePlugin extends Plugin {

    @Override
    public void onEnable() {
        UltrisBungeeApi api = UltrisBungeeApi.get();

        api.on(InputbarResponsePacket.class, (nrc, reply) -> getLogger().info(nrc.player().getName() + " typed " + reply.input()));
    }
}
```

Handlers run on netty threads. Schedule through `ProxyServer.getScheduler()` before touching connection state.

## Fabric

```java
public final class MyMod implements DedicatedServerModInitializer {

    @Override
    public void onInitializeServer() {
        UltrisFabricApi api = UltrisFabricApi.get();

        api.on(AckPacket.class, (nrc, ack) -> System.out.println(nrc.uuid() + " acked"));
    }
}
```

`get()` works after the adapter's `onInitializeServer` ran. Call it from your own initializer or later, never from a static initializer.

## NeoForge and Forge

```java
@Mod("mymod")
public final class MyMod {

    public MyMod() {
        NeoForge.EVENT_BUS.addListener((ServerStartedEvent event) -> {
            UltrisNeoForgeApi api = UltrisNeoForgeApi.get();
            api.on(AckPacket.class, (nrc, ack) -> System.out.println(nrc.uuid() + " acked"));
        });
    }
}
```

On Forge use `MinecraftForge.EVENT_BUS` and `UltrisForgeApi`. The adapter creates its API in its mod constructor, and mod construction order is not guaranteed. So call `get()` from a lifecycle event as shown, not from your own constructor.
