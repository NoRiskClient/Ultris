# Shipped Adapters

An adapter is the plugin or mod you install on the server. It owns the plugin channel, boots the core engine, exposes the [platform API](platform-apis.md) and forwards three events into core. Every adapter has the same file layout:

```
<platform>/
  Ultris<Platform>          entry point: plugin main class or mod initializer
  Ultris<Platform>Api             developer facade, static get()
  Nrc<Platform>Player             wrapper around NrcPlayer with the native player
  internal/<Platform>Platform     implements Platform.send(UUID, byte[])
  internal/Ultris<Platform>ApiImpl
  internal/listener/*             channel-registered, message, quit hooks
```

`internal` packages are not API. Anything outside `internal` is stable.

## Overview

| Module | Entry point | Facade | Channel-registered hook | Message hook | Quit hook |
|---|---|---|---|---|---|
| bukkit | `UltrisBukkit` | `UltrisBukkitApi` | `PlayerRegisterChannelEvent` | `IncomingMessageListener` | `PlayerQuitEvent` |
| velocity | `UltrisVelocity` | `UltrisVelocityApi` | `PlayerChannelRegisterEvent` | `PluginMessageEvent` | `DisconnectEvent` |
| bungeecord | `UltrisBungee` | `UltrisBungeeApi` | `PluginMessageEvent` tag `minecraft:register` or `REGISTER` | `PluginMessageEvent` | `PlayerDisconnectEvent` |
| fabric | `UltrisFabric` | `UltrisFabricApi` | `S2CPlayChannelEvents.REGISTER` | `ServerPlayNetworking` receiver | `ServerPlayConnectionEvents.DISCONNECT` |
| neoforge | `UltrisNeoForge` | `UltrisNeoForgeApi` | tick poll on `NetworkRegistry.hasChannel` | `RegisterPayloadHandlersEvent` registrar | `PlayerLoggedOutEvent` |
| forge | `UltrisForge` | `UltrisForgeApi` | tick poll on `Channel.isRemotePresent` | `ChannelBuilder` payload channel | `PlayerLoggedOutEvent` |

## Version ranges

| Adapter | Bound to | Runs on | Why |
|---|---|---|---|
| bukkit | Bukkit API | 1.13 to latest, Java 17+ | The calls used exist since 1.7. Compiled against `paper-api 1.20.4` so Java 17 servers still load it. |
| velocity | Velocity API 3 | every Velocity 3.x | Proxy API, no Minecraft version involved. |
| bungeecord | Bungee API | every BungeeCord and Waterfall | Proxy API, handles both register tags. |
| fabric | intermediary names | 1.21 to latest, one jar | Remapped to intermediary at build time, which survives Mojang renames such as `ResourceLocation` to `Identifier`. |
| neoforge | Mojang names | 1.21.11 to latest | NeoForge runs with Mojang names, a class rename breaks the jar. `Identifier` exists from 1.21.11. |
| forge | Mojang names | 1.21.10 until Forge adopts the `Identifier` rename | Same as NeoForge, one line to update when it happens. |

## Bukkit, Paper, Spigot, Purpur, Folia

- Plugin name `Ultris`, `api-version: 1.13`, one jar for every fork.
- Bukkit drops `sendPluginMessage` to clients that never registered the channel, so the handshake starts on `PlayerRegisterChannelEvent`, never on join.
- `onDisable` unregisters both plugin channels and every listener, so `/reload` works.
- Handlers run on the main thread.

## Velocity

- Plugin id `ultris`, Velocity 3.x, Java 17.
- Client messages are not marked handled. A backend running the Bukkit adapter still receives them. Run the adapter on the proxy or on the backends, not both, or the client gets two handshakes.
- The channel is unregistered on `ProxyShutdownEvent`.

## BungeeCord, Waterfall

- Handles the modern `minecraft:register` tag and the legacy `REGISTER` tag from 1.12 and older clients.
- `onDisable` unregisters the channel and the listeners.
- Handlers run on netty threads.

## Fabric

- Dedicated server only, needs Fabric API. Two jars from one shared source (`fabric/common`): `1.20.1` for Minecraft 1.20.1 to 1.20.4 and `1.20.5` for 1.20.5 and newer. Only `FabricTransport` differs.
- `1.20.5`: raw bytes travel in a `RawPayload` registered for both directions with `PayloadTypeRegistry`. Built against 1.20.6, intermediary keeps it working on newer versions.
- `1.20.1`: the legacy channel API, `ServerPlayNetworking.registerGlobalReceiver(ResourceLocation, ...)`, messages are moved to the server thread.
- `FabricPlatform` tracks the running `MinecraftServer` through `SERVER_STARTING` and `SERVER_STOPPED`, so `send` and `NrcFabricPlayer.player()` are no-ops between server lifetimes.
- Handlers run on the server thread.

The `1.20.5` jar touches only these Minecraft members:

| Used | Since |
|---|---|
| `ResourceLocation.tryParse(String)` (`Identifier` since 1.21.11, same intermediary) | forever |
| `CustomPacketPayload.Type`, `CustomPacketPayload.codec` | 1.20.5 |
| `StreamCodec`, `FriendlyByteBuf.readableBytes` / `readBytes` / `writeBytes` | 1.20.5 |
| `MinecraftServer.getPlayerList().getPlayer(UUID)` | forever |
| `ServerPlayer.getUUID()` | forever |
| Fabric API `networking-api-v1` payload API | 1.20.5 |

## NeoForge

- Dedicated server only, mod id `ultris`. Two jars from `neoforge/common`: `1.21.1` for Minecraft 1.21.1 to 1.21.10 and `1.21.11` for 1.21.11 and newer. Only `RawPayload` differs, because Mojang renamed `ResourceLocation` to `Identifier` in 1.21.11.
- The payload is registered as `optional()` so vanilla clients without a mod list are accepted.
- NeoForge has no event for the vanilla `minecraft:register` message. `PlayerListener` feeds each login to core `ChannelPoller`, which polls `NetworkRegistry.hasChannel` once per tick for up to 10 s, then starts the handshake. Players that never register the channel drop out of the poll silently.
- `NeoForgePlatform.send` checks `hasChannel` again before sending, so a packet to a vanilla client is dropped instead of throwing.

## Forge

- Dedicated server only, mod id `ultris`. `forge/common` holds the API, `1.20.1` (Forge 47, built with ModDevGradle legacyforge and reobfuscated to SRG) and `1.21.10` (Forge 60+) hold the networking.
- `1.20.1` uses an `EventNetworkChannel` accepting missing or vanilla remotes and sends `ClientboundCustomPayloadPacket` directly.
- `1.21.10`: `ForgeChannel` builds the optional payload channel. Its handler resolves the core API lazily, because the channel has to exist before the core engine is created.
- Same tick poll strategy as NeoForge, using `Channel.isRemotePresent`.

## Verifying an adapter by hand

There is no live-server test in the repo. With a NoRisk Client:

1. Join. The server log shows nothing on success, a `Rejected … unsupported protocol` warning on a protocol mismatch.
2. From another plugin, `Ultris<Platform>Api.get().players()` lists the player.
3. Send a `ToastPacket`, it appears on the client.
4. Send an `InputbarPacket` through `request`, the reply completes the future.

The `example` module in this repo is a Paper plugin with a `/nrcapi` command that sends every packet to the sender.
