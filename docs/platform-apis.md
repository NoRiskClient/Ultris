# Platform APIs

Every adapter ships a developer API that mirrors [`UltrisApi`](api.md) but speaks the platform's own player type. The shape is identical on all six platforms:

| Method | Description |
|---|---|
| `static Ultris<Platform>Api get()` | The running facade. Throws `IllegalStateException` when the adapter plugin or mod is not loaded. |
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
| `boolean hasNrcPlus()` | Whether the player has NoRisk Client+, from the handshake. |
| `CompletableFuture<List<InstalledMod>> mods()` | Requests the loaded mods with `installed_mods`, completes with the `installed_mods_response`. |
| `void send(Packet)` | Fire and forget. |
| `<R extends Packet> CompletableFuture<R> request(Packet, Class<R>)` | Request with typed reply, 30 s timeout. |

Wrappers are value objects: two wrappers for the same UUID are equal, and creating one is free.

## Bukkit, Paper, Spigot

Package `gg.norisk.ultris.bukkit`. Depend on `gg.norisk:ultris-bukkit` and `depend: [ Ultris ]`.

| Type | Native |
|---|---|
| `UltrisBukkitApi` | `org.bukkit.entity.Player` |
| `NrcBukkitPlayer.player()` | `Player`, resolved through `Bukkit.getPlayer(uuid)` |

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

Handlers run on the main thread. Replies to `request` arrive on the main thread too, but keep the scheduler hop if you chain async work.

## Velocity

Package `gg.norisk.ultris.velocity`. Depend on `gg.norisk:ultris-velocity` and `@Dependency(id = "ultris")`.

| Type | Native |
|---|---|
| `UltrisVelocityApi` | `com.velocitypowered.api.proxy.Player` |
| `NrcVelocityPlayer.player()` | `Optional<Player>` through `ProxyServer.getPlayer(uuid)` |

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

Handlers run on Velocity's event executor. Messages are not marked handled, so a backend adapter still sees them.

## BungeeCord, Waterfall

Package `gg.norisk.ultris.bungeecord`. Depend on `gg.norisk:ultris-bungeecord` and `depends: [ Ultris ]`.

| Type | Native |
|---|---|
| `UltrisBungeeApi` | `net.md_5.bungee.api.connection.ProxiedPlayer` |
| `NrcBungeePlayer.player()` / `proxiedPlayer()` | `ProxiedPlayer` through `ProxyServer.getInstance().getPlayer(uuid)` |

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

Package `gg.norisk.ultris.fabric`. Depend on the mod jar in your dev environment and declare `"ultris": "*"` in `fabric.mod.json`.

| Type | Native |
|---|---|
| `UltrisFabricApi` | `net.minecraft.server.level.ServerPlayer` |
| `NrcFabricPlayer.player()` | `ServerPlayer` through the running `MinecraftServer` player list |

```java
public final class MyMod implements DedicatedServerModInitializer {

    @Override
    public void onInitializeServer() {
        UltrisFabricApi api = UltrisFabricApi.get();

        api.on(AckPacket.class, (nrc, ack) -> System.out.println(nrc.uuid() + " acked"));
    }
}
```

`UltrisFabricApi.get()` is available after the adapter's `onInitializeServer` ran, so call it from your own initializer or later, never from a static initializer.

## NeoForge

Package `gg.norisk.ultris.neoforge`. Depend on the mod jar and add `ultris` as a required dependency in `neoforge.mods.toml`.

| Type | Native |
|---|---|
| `UltrisNeoForgeApi` | `net.minecraft.server.level.ServerPlayer` |
| `NrcNeoForgePlayer.player()` | `ServerPlayer` through `ServerLifecycleHooks.getCurrentServer()` |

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

The adapter creates its API in its mod constructor. Because mod construction order is not guaranteed, resolve `get()` from a lifecycle event as shown, not from your own constructor.

## Forge

Package `gg.norisk.ultris.forge`. Depend on the mod jar and add `ultris` as a mandatory dependency in `mods.toml`.

| Type | Native |
|---|---|
| `UltrisForgeApi` | `net.minecraft.server.level.ServerPlayer` |
| `NrcForgePlayer.player()` | `ServerPlayer` through `ServerLifecycleHooks.getCurrentServer()` |

```java
@Mod("mymod")
public final class MyMod {

    public MyMod() {
        MinecraftForge.EVENT_BUS.addListener((ServerStartedEvent event) -> {
            UltrisForgeApi api = UltrisForgeApi.get();
            api.on(AckPacket.class, (nrc, ack) -> LOGGER.info("{} acked", nrc.player().getGameProfile().getName()));
        });
    }
}
```

Same construction-order note as NeoForge.
