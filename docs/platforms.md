# Shipped Adapters

An adapter is the plugin or mod you install on the server. It owns the plugin channel, boots core, exposes the [platform API](platform-apis.md) and forwards three events into core. Every adapter has the same layout:

```
<platform>/
  Ultris<Platform>                entry point: plugin main class or mod initializer
  Ultris<Platform>Api             developer facade, static get()
  Nrc<Platform>Player             wrapper around NrcPlayer with the native player
  internal/<Platform>Platform     implements Platform.send(UUID, byte[])
  internal/Ultris<Platform>ApiImpl
  internal/listener/*             channel-registered, message, quit hooks
```

`internal` packages are not API. Everything outside them is stable.

## Hooks

| Module | Entry point | Channel registered | Message | Quit |
|---|---|---|---|---|
| bukkit | `UltrisBukkit` | `PlayerRegisterChannelEvent` | `IncomingMessageListener` | `PlayerQuitEvent` |
| velocity | `UltrisVelocity` | `PlayerChannelRegisterEvent` | `PluginMessageEvent` | `DisconnectEvent` |
| bungeecord | `UltrisBungee` | `PluginMessageEvent` tag `minecraft:register` or `REGISTER` | `PluginMessageEvent` | `PlayerDisconnectEvent` |
| fabric | `UltrisFabric` | `S2CPlayChannelEvents.REGISTER` | `ServerPlayNetworking` receiver | `ServerPlayConnectionEvents.DISCONNECT` |
| neoforge | `UltrisNeoForge` | tick poll on `NetworkRegistry.hasChannel` | `RegisterPayloadHandlersEvent` registrar | `PlayerLoggedOutEvent` |
| forge | `UltrisForge` | tick poll on `Channel.isRemotePresent` | `ChannelBuilder` payload channel (1.21.10), `EventNetworkChannel` (1.20.1) | `PlayerLoggedOutEvent` |

## Version ranges

| Jar | Runs on | Bound to |
|---|---|---|
| `ultris-bukkit` | Bukkit API 1.13+, Java 17+ | Bukkit API. Calls used exist since 1.7. Compiled against `paper-api 1.20.4` so Java 17 servers load it. |
| `ultris-velocity` | Velocity 3.x | Proxy API, no Minecraft version involved. |
| `ultris-bungeecord` | every BungeeCord and Waterfall | Proxy API. |
| `ultris-fabric-1.20.1` | Minecraft 1.20.1 to 1.20.4 | Intermediary names, legacy channel API. |
| `ultris-fabric-1.20.5` | Minecraft 1.20.5+ | Intermediary names, payload API. Survives Mojang renames such as `ResourceLocation` to `Identifier`. |
| `ultris-neoforge-1.21.1` | Minecraft 1.21.1 to 1.21.10 | Mojang names, `ResourceLocation`. |
| `ultris-neoforge-1.21.11` | Minecraft 1.21.11+ | Mojang names, `Identifier`. |
| `ultris-forge-1.20.1` | Minecraft 1.20.1, Forge 47 | SRG names (reobfuscated). |
| `ultris-forge-1.21.10` | Minecraft 1.21.10+, Forge 60+ | Mojang names. Needs a new jar when Forge adopts the `Identifier` rename. |

Mojang-named jars break on a class rename. That is why NeoForge and Forge ship one jar per range.

## Notes per platform

**Bukkit, Paper, Spigot, Purpur, Folia**
- Plugin name `Ultris`, `api-version: 1.13`, one jar for every fork.
- Bukkit drops `sendPluginMessage` to clients that never registered the channel. So the handshake starts on `PlayerRegisterChannelEvent`, never on join.
- `onDisable` unregisters both plugin channels and every listener, so `/reload` works.

**Velocity**
- Plugin id `ultris`, Java 17.
- Client messages are not marked handled, so a backend with the Bukkit adapter still gets them. Run the adapter on the proxy or on the backends, not both. Otherwise the client gets two handshakes.
- The channel is unregistered on `ProxyShutdownEvent`.

**BungeeCord, Waterfall**
- Handles the modern `minecraft:register` tag and the legacy `REGISTER` tag of 1.12 and older clients.
- `onDisable` unregisters the channel and the listeners.

**Fabric**
- Dedicated server only, needs Fabric API. Both jars build from `fabric/common`, only `FabricTransport` differs.
- `1.20.5`: raw bytes travel in a `RawPayload` registered for both directions with `PayloadTypeRegistry`. Built against 1.20.6.
- `1.20.1`: legacy `ServerPlayNetworking.registerGlobalReceiver(ResourceLocation, ...)`. Messages are moved to the server thread.
- `FabricPlatform` tracks the server through `SERVER_STARTING` and `SERVER_STOPPED`. Between server lifetimes, `send` and `NrcFabricPlayer.player()` do nothing.

**NeoForge**
- Dedicated server only, mod id `ultris`. Both jars build from `neoforge/common`, only `RawPayload` differs (`ResourceLocation` became `Identifier` in 1.21.11).
- The payload is registered as `optional()`, so vanilla clients without a mod list are accepted.
- NeoForge has no event for `minecraft:register`. `PlayerListener` feeds each login to core `ChannelPoller`, which checks `NetworkRegistry.hasChannel` once per tick for up to 10 s, then starts the handshake. Players that never register drop out silently.
- `NeoForgePlatform.send` checks `hasChannel` again, so a packet to a vanilla client is dropped instead of throwing.

**Forge**
- Dedicated server only, mod id `ultris`. `forge/common` holds the API. `1.20.1` (ModDevGradle legacyforge) and `1.21.10` hold entry point and networking.
- `1.20.1`: an `EventNetworkChannel` that accepts missing or vanilla remotes, sends `ClientboundCustomPayloadPacket` directly.
- `1.21.10`: `ForgeChannel` builds the optional payload channel. Its handler resolves the core API lazily, because the channel must exist before core is created.
- Same tick poll as NeoForge, with `Channel.isRemotePresent`.

## Verifying an adapter by hand

There is no live-server test. With a NoRisk Client:

1. Join. The log shows nothing on success, `Rejected … unsupported protocol` on a protocol mismatch.
2. From another plugin, `Ultris<Platform>Api.get().isNrc(player)` completes with `true`.
3. Send a `ToastPacket`. It appears on the client.
4. Send an `InputbarPacket` with `request`. The reply completes the future.

The `example` module is a Paper plugin whose `/nrcapi` command sends every packet to the sender.

## Details: Minecraft members used by `fabric-1.20.5`

| Used | Since |
|---|---|
| `ResourceLocation.tryParse(String)` (`Identifier` since 1.21.11, same intermediary) | always |
| `CustomPacketPayload.Type`, `CustomPacketPayload.codec` | 1.20.5 |
| `StreamCodec`, `FriendlyByteBuf.readableBytes` / `readBytes` / `writeBytes` | 1.20.5 |
| `MinecraftServer.getPlayerList().getPlayer(UUID)` | always |
| `ServerPlayer.getUUID()` | always |
| Fabric API `networking-api-v1` payload API | 1.20.5 |
