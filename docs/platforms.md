# Shipped Adapters

An adapter is the plugin or mod you install on the server. It owns the plugin channel, boots the core engine, exposes the [platform API](platform-apis.md) and forwards three events into core. Every adapter has the same file layout:

```
<platform>/
  NrcServerApi<Platform>          entry point: plugin main class or mod initializer
  NoRisk<Platform>Api             developer facade, static get()
  Nrc<Platform>Player             wrapper around NrcPlayer with the native player
  internal/<Platform>Platform     implements Platform.send(UUID, byte[])
  internal/NoRisk<Platform>ApiImpl
  internal/listener/*             channel-registered, message, quit hooks
```

`internal` packages are not API. Anything outside `internal` is stable.

## Overview

| Module | Entry point | Facade | Channel-registered hook | Message hook | Quit hook |
|---|---|---|---|---|---|
| bukkit | `NrcServerApiBukkit` | `NoRiskBukkitApi` | `PlayerRegisterChannelEvent` | `IncomingMessageListener` | `PlayerQuitEvent` |
| velocity | `NrcServerApiVelocity` | `NoRiskVelocityApi` | `PlayerChannelRegisterEvent` | `PluginMessageEvent` | `DisconnectEvent` |
| bungeecord | `NrcServerApiBungee` | `NoRiskBungeeApi` | `PluginMessageEvent` tag `minecraft:register` or `REGISTER` | `PluginMessageEvent` | `PlayerDisconnectEvent` |
| fabric | `NrcServerApiFabric` | `NoRiskFabricApi` | `S2CPlayChannelEvents.REGISTER` | `ServerPlayNetworking` receiver | `ServerPlayConnectionEvents.DISCONNECT` |
| neoforge | `NrcServerApiNeoForge` | `NoRiskNeoForgeApi` | tick poll on `NetworkRegistry.hasChannel` | `RegisterPayloadHandlersEvent` registrar | `PlayerLoggedOutEvent` |
| forge | `NrcServerApiForge` | `NoRiskForgeApi` | tick poll on `Channel.isRemotePresent` | `ChannelBuilder` payload channel | `PlayerLoggedOutEvent` |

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

- Plugin name `NoRiskClientServerAPI`, `api-version: 1.13`, one jar for every fork.
- Bukkit drops `sendPluginMessage` to clients that never registered the channel, so the handshake starts on `PlayerRegisterChannelEvent`, never on join.
- `onDisable` unregisters both plugin channels and every listener, so `/reload` works.
- Handlers run on the main thread.

## Velocity

- Plugin id `nrc-server-api`, Velocity 3.x, Java 17.
- Client messages are not marked handled. A backend running the Bukkit adapter still receives them. Run the adapter on the proxy or on the backends, not both, or the client gets two handshakes.
- The channel is unregistered on `ProxyShutdownEvent`.

## BungeeCord, Waterfall

- Handles the modern `minecraft:register` tag and the legacy `REGISTER` tag from 1.12 and older clients.
- `onDisable` unregisters the channel and the listeners.
- Handlers run on netty threads.

## Fabric

- Dedicated server only, needs Fabric API, Minecraft 1.21 and newer from one jar.
- Raw bytes travel in a `RawPayload` registered for both directions with `PayloadTypeRegistry`.
- `FabricPlatform` tracks the running `MinecraftServer` through `SERVER_STARTING` and `SERVER_STOPPED`, so `send` and `NrcFabricPlayer.player()` are no-ops between server lifetimes.
- Handlers run on the server thread.

Only six Minecraft members are touched, all stable since 1.21:

| Used | Since |
|---|---|
| `Identifier.parse(String)` | 1.21 |
| `CustomPacketPayload.Type`, `CustomPacketPayload.codec` | 1.20.5 |
| `StreamCodec`, `FriendlyByteBuf.readableBytes` / `readBytes` / `writeBytes` | 1.20.5 |
| `MinecraftServer.getPlayerList().getPlayer(UUID)` | forever |
| `ServerPlayer.getUUID()` | forever |
| Fabric API `networking-api-v1` payload API | 1.20.5 |

## NeoForge

- NeoForge 21.11+ on Minecraft 1.21.11+, dedicated server only, mod id `nrc_server_api`.
- The payload is registered as `optional()` so vanilla clients without a mod list are accepted.
- NeoForge has no event for the vanilla `minecraft:register` message. `PlayerListener` remembers each login and polls `NetworkRegistry.hasChannel` once per tick for up to 10 s, then starts the handshake. Players that never register the channel drop out of the poll silently.
- `NeoForgePlatform.send` checks `hasChannel` again before sending, so a packet to a vanilla client is dropped instead of throwing.

## Forge

- MinecraftForge 60+ on Minecraft 1.21.10+, dedicated server only, mod id `nrc_server_api`.
- `ForgeChannel` builds the optional payload channel. Its handler resolves the core API lazily, because the channel has to exist before the core engine is created.
- Same tick poll strategy as NeoForge, using `Channel.isRemotePresent`.

## Verifying an adapter by hand

There is no live-server test in the repo. With a NoRisk Client:

1. Join. The server log shows nothing on success, a `Rejected … unsupported protocol` warning on a protocol mismatch.
2. From another plugin, `NoRisk<Platform>Api.get().players()` lists the player.
3. Send a `ToastPacket`, it appears on the client.
4. Send an `InputbarPacket` through `request`, the reply completes the future.

The `example` module in this repo is a Paper plugin with a `/nrcapi` command that sends every packet to the sender.
