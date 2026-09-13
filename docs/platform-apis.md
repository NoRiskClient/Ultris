# Platform APIs

Every adapter ships a developer API that mirrors [`NoRiskServerApi`](api.md) but speaks the platform's own player type. The shape is identical on all six platforms:

| Method | Description |
|---|---|
| `static NoRisk<Platform>Api get()` | The running facade. Throws `IllegalStateException` when the adapter plugin or mod is not loaded. |
| `CompletableFuture<Optional<Nrc<Platform>Player>> getNrc(<NativePlayer>)` | Session lookup by native player object (completes within 10 s). |
| `CompletableFuture<Optional<Nrc<Platform>Player>> getNrc(UUID)` | Session lookup by id (completes within 10 s). |
| `CompletableFuture<Boolean> isNrc(<NativePlayer>)` / `isNrc(UUID)` | Whether the handshake was accepted (completes within 10 s). |
| `<T extends Packet> void on(Class<T>, BiConsumer<Nrc<Platform>Player, T>)` | Packet listener. |

And every `Nrc<Platform>Player` wrapper offers:

| Method | Description |
|---|---|
| `player()` | The native player object. Nullable on Bukkit, Bungee, Fabric, NeoForge and Forge when the player already left, `Optional` on Velocity. |
| `NrcPlayer handle()` | The underlying core session. |
| `UUID uuid()` | Player id. |
| `HandshakeResponsePacket handshake()` | Client metadata. |
| `int protocolVersion()` | Negotiated protocol. |
| `void send(Packet)` | Fire and forget. |
| `<R extends Packet> CompletableFuture<R> request(Packet, Class<R>)` | Request with typed reply, 30 s timeout. |

Wrappers are value objects: two wrappers for the same UUID are equal, and creating one is free.

## Bukkit, Paper, Spigot

Package `gg.norisk.serverapi.bukkit`. Depend on `gg.norisk:nrc-server-api-bukkit` and `depend: [ NoRiskClientServerAPI ]`.

| Type | Native |
|---|---|
| `NoRiskBukkitApi` | `org.bukkit.entity.Player` |
| `NrcBukkitPlayer.player()` | `Player`, resolved through `Bukkit.getPlayer(uuid)` |

```java
public final class MyPlugin extends JavaPlugin {

    @Override
    public void onEnable() {
        NoRiskBukkitApi api = NoRiskBukkitApi.get();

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

Handlers run on the main thread. Replies to `request` arrive on the main thread too, but keep the scheduler hop if you chain async work.

## Velocity

Package `gg.norisk.serverapi.velocity`. Depend on `gg.norisk:nrc-server-api-velocity` and `@Dependency(id = "nrc-server-api")`.

| Type | Native |
|---|---|
| `NoRiskVelocityApi` | `com.velocitypowered.api.proxy.Player` |
| `NrcVelocityPlayer.player()` | `Optional<Player>` through `ProxyServer.getPlayer(uuid)` |

```java
@Plugin(id = "myplugin", dependencies = @Dependency(id = "nrc-server-api"))
public final class MyPlugin {

    @Subscribe
    public void onInit(ProxyInitializeEvent event) {
        NoRiskVelocityApi api = NoRiskVelocityApi.get();

        api.on(AckPacket.class, (nrc, ack) -> logger.info("{} acked", nrc.uuid()));
    }
}
```

Handlers run on Velocity's event executor. Messages are not marked handled, so a backend adapter still sees them.

## BungeeCord, Waterfall

Package `gg.norisk.serverapi.bungeecord`. Depend on `gg.norisk:nrc-server-api-bungeecord` and `depends: [ NoRiskClientServerAPI ]`.

| Type | Native |
|---|---|
| `NoRiskBungeeApi` | `net.md_5.bungee.api.connection.ProxiedPlayer` |
| `NrcBungeePlayer.player()` / `proxiedPlayer()` | `ProxiedPlayer` through `ProxyServer.getInstance().getPlayer(uuid)` |

```java
public final class MyBungeePlugin extends Plugin {

    @Override
    public void onEnable() {
        NoRiskBungeeApi api = NoRiskBungeeApi.get();

        api.on(InputbarResponsePacket.class, (nrc, reply) -> getLogger().info(nrc.player().getName() + " typed " + reply.input()));
    }
}
```

Handlers run on netty threads. Schedule through `ProxyServer.getScheduler()` before touching connection state.

## Fabric

Package `gg.norisk.serverapi.fabric`. Depend on the mod jar in your dev environment and declare `"nrc-server-api": "*"` in `fabric.mod.json`.

| Type | Native |
|---|---|
| `NoRiskFabricApi` | `net.minecraft.server.level.ServerPlayer` |
| `NrcFabricPlayer.player()` | `ServerPlayer` through the running `MinecraftServer` player list |

```java
public final class MyMod implements DedicatedServerModInitializer {

    @Override
    public void onInitializeServer() {
        NoRiskFabricApi api = NoRiskFabricApi.get();

        api.on(AckPacket.class, (nrc, ack) -> System.out.println(nrc.uuid() + " acked"));
    }
}
```

`NoRiskFabricApi.get()` is available after the adapter's `onInitializeServer` ran, so call it from your own initializer or later, never from a static initializer.

## NeoForge

Package `gg.norisk.serverapi.neoforge`. Depend on the mod jar and add `nrc_server_api` as a required dependency in `neoforge.mods.toml`.

| Type | Native |
|---|---|
| `NoRiskNeoForgeApi` | `net.minecraft.server.level.ServerPlayer` |
| `NrcNeoForgePlayer.player()` | `ServerPlayer` through `ServerLifecycleHooks.getCurrentServer()` |

```java
@Mod("mymod")
public final class MyMod {

    public MyMod() {
        NeoForge.EVENT_BUS.addListener((ServerStartedEvent event) -> {
            NoRiskNeoForgeApi api = NoRiskNeoForgeApi.get();
            api.on(AckPacket.class, (nrc, ack) -> System.out.println(nrc.uuid() + " acked"));
        });
    }
}
```

The adapter creates its API in its mod constructor. Because mod construction order is not guaranteed, resolve `get()` from a lifecycle event as shown, not from your own constructor.

## Forge

Package `gg.norisk.serverapi.forge`. Depend on the mod jar and add `nrc_server_api` as a mandatory dependency in `mods.toml`.

| Type | Native |
|---|---|
| `NoRiskForgeApi` | `net.minecraft.server.level.ServerPlayer` |
| `NrcForgePlayer.player()` | `ServerPlayer` through `ServerLifecycleHooks.getCurrentServer()` |

```java
@Mod("mymod")
public final class MyMod {

    public MyMod() {
        MinecraftForge.EVENT_BUS.addListener((ServerStartedEvent event) -> {
            NoRiskForgeApi api = NoRiskForgeApi.get();
            api.on(AckPacket.class, (nrc, ack) -> LOGGER.info("{} acked", nrc.player().getGameProfile().getName()));
        });
    }
}
```

Same construction-order note as NeoForge.
