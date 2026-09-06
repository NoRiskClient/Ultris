# Platform APIs

Every adapter ships a developer API that mirrors [`NoRiskServerApi`](api.md) but speaks the platform's own player type. The shape is identical on all six platforms:

| Method | Description |
|---|---|
| `static NoRisk<Platform>Api get()` | The running facade. Throws `IllegalStateException` when the adapter plugin or mod is not loaded. |
| `Optional<Nrc<Platform>Player> player(<NativePlayer>)` | Session lookup by native player object. |
| `Optional<Nrc<Platform>Player> player(UUID)` | Session lookup by id. |
| `boolean isNrcPlayer(<NativePlayer>)` / `isNrcPlayer(UUID)` | Whether the handshake was accepted. |
| `Collection<Nrc<Platform>Player> players()` | Every accepted session, wrapped. |
| `<T extends Packet> void on(Class<T>, BiConsumer<Nrc<Platform>Player, T>)` | Packet listener. |
| `void onJoin(Consumer<Nrc<Platform>Player>)` | Handshake accepted. |
| `void onQuit(Consumer<Nrc<Platform>Player>)` | Player left. |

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

        api.onJoin(nrc -> {
            Player player = nrc.player();
            nrc.send(new ToastPacket("Welcome " + player.getName(), "You are on " + getServer().getName(), true, false, nrc.uuid(), ToastType.SUCCESS));
            nrc.send(new WheelPacket("Spawn", "/spawn"));
        });

        getCommand("nick").setExecutor((sender, command, label, args) -> {
            api.player((Player) sender).ifPresent(nrc ->
                nrc.request(new InputbarPacket("Nickname", "max 16 chars", 16), InputbarResponsePacket.class)
                   .thenAccept(reply -> getServer().getScheduler().runTask(this, () -> applyNick(nrc.player(), reply))));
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

        api.onJoin(nrc -> nrc.player().ifPresent(player -> {
            String server = player.getCurrentServer().map(s -> s.getServerInfo().getName()).orElse("lobby");
            nrc.send(new GamemodePacket(server));
        }));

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

        api.onJoin(nrc -> {
            ProxiedPlayer proxied = nrc.player();
            nrc.send(new ToastPacket("Welcome", "Connected via " + proxied.getServer().getInfo().getName(), true, false, nrc.uuid(), ToastType.SUCCESS));
        });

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

        api.onJoin(nrc -> {
            ServerPlayer player = nrc.player();
            nrc.send(new BeaconBeamPacket(new Coordinates(player.getX(), player.getY(), player.getZ()), Dimension.OVERWORLD, new Color(85, 212, 255)));
        });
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
            api.onJoin(nrc -> nrc.send(new ModuleDeactivatePacket(List.of(Module.FULL_BRIGHT, Module.ZOOM))));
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
