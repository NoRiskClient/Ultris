# Platforms

Every platform module connects the host server to the core. It does three things:

1. Registers the `nrc:server_api` plugin channel with the server software.
2. Calls `NoRiskServerApi.create(platform)` to initialize the core engine (and initializes platform-specific developer facades like `NoRiskBungeeApiImpl.create(api)`).
3. Forwards three events into core: **channel registered**, **message received**, **player quit**.
4. Implements the outbound `Platform` SPI (`send(UUID, byte[])`).

Core never sees a Minecraft class. The adapter never sees a packet. That boundary is what makes the API portable.

## Shipped adapters

| Module | Class | Channel-registered hook | Message hook | Quit hook | Lines |
|---|---|---|---|---|---|
| bukkit | `NrcServerApiBukkit` | `PlayerRegisterChannelEvent` | `PluginMessageListener` | `PlayerQuitEvent` | 55 |
| velocity | `NrcServerApiVelocity` | `PlayerChannelRegisterEvent` | `PluginMessageEvent` | `DisconnectEvent` | 70 |
| bungeecord | `NrcServerApiBungee` | `PluginMessageEvent` tag `minecraft:register` / `REGISTER` | `PluginMessageEvent` | `PlayerDisconnectEvent` | 60 |
| fabric | `NrcServerApiFabric` | `S2CPlayChannelEvents.REGISTER` | `ServerPlayNetworking.registerGlobalReceiver` | `ServerPlayConnectionEvents.DISCONNECT` | 80 |
| neoforge | `NrcServerApiNeoForge` | tick poll on `NetworkRegistry.hasChannel` | `RegisterPayloadHandlersEvent` registrar | `PlayerLoggedOutEvent` | 110 |
| forge | `NrcServerApiForge` | tick poll on `Channel.isRemotePresent` | `ChannelBuilder` payload channel | `PlayerLoggedOutEvent` | 115 |

### Bukkit (Paper, Spigot, Purpur, Folia, …)

- One jar for every fork. Plugin name `NoRiskClientServerAPI`, `api-version: 1.13`.
- Compiled against `paper-api 1.20.4` on purpose: the Bukkit calls used have existed since 1.7, and compiling against an older API keeps the jar runnable on Java 17 servers. The same jar runs on 1.21.x and 26.x.
- Bukkit silently drops `sendPluginMessage` to clients that never registered the channel, so the handshake starts on `PlayerRegisterChannelEvent`, not on join.
- Messages arrive on the main thread.

### Velocity

- Plugin id `nrc-server-api`. Velocity 3.x, Java 17.
- Client messages are **not** marked handled, so a backend running the Bukkit module still receives them. Run the module on the proxy *or* on the backends, not both, or the client gets two handshakes.

### BungeeCord / Waterfall

- Provides the `NoRiskBungeeApi` developer facade and `NrcBungeePlayer` wrapper for native `ProxiedPlayer` operations.
- Handles the modern `minecraft:register` tag and the legacy `REGISTER` tag from 1.12 and older clients.
- Messages arrive on netty threads.

### Fabric

- Dedicated server only, needs Fabric API, Minecraft **1.21 and newer** from one jar.
- Wraps raw bytes in a `RawPayload` `CustomPacketPayload`, registered for both directions with `PayloadTypeRegistry`.
- Messages arrive on the server thread.

Why one jar covers many versions: Fabric mods are compiled against Mojang names but **remapped to intermediary names** at build time. Intermediary names are stable across Minecraft versions even when Mojang renames a class, so the 1.21.11 rename of `ResourceLocation` to `Identifier` does not affect the shipped jar. The module only touches six Minecraft members, all present since 1.21 with unchanged intermediary names:

| Used | Since |
|---|---|
| `Identifier.parse(String)` | 1.21 |
| `CustomPacketPayload.Type`, `CustomPacketPayload.codec` | 1.20.5 |
| `StreamCodec`, `FriendlyByteBuf.readableBytes` / `readBytes` / `writeBytes` | 1.20.5 |
| `MinecraftServer.getPlayerList().getPlayer(UUID)` | forever |
| `ServerPlayer.getUUID()` | forever |
| Fabric API `networking-api-v1` payload API | 1.20.5 |

If Mojang ever changes one of these methods' signatures, the fix is a second Fabric module for that version range, not a change to core.

### NeoForge

- NeoForge 21.11+ on Minecraft 1.21.11+, dedicated server only. Mod id `nrc_server_api`.
- Registers the payload as `optional()` so vanilla clients without a NeoForge mod list are accepted.
- NeoForge exposes no event for the vanilla `minecraft:register` message, so the adapter polls `NetworkRegistry.hasChannel(connection, id)` once per tick for up to 10 s after login and starts the handshake as soon as the channel shows up. Players that never register the channel are dropped from the poll silently.
- Runs with Mojang names at runtime, so the jar is bound to name stability, not to a version number. `Identifier` is 1.21.11+, hence the minimum.

### Forge

- MinecraftForge 60+ on Minecraft 1.21.10+, dedicated server only. Mod id `nrc_server_api`.
- Same optional-channel and tick-poll strategy as NeoForge, using `Channel.isRemotePresent(connection)`.
- Forge 1.21.10 still names the class `ResourceLocation`. When Forge moves to a Minecraft version with the `Identifier` rename, this module needs a one-line update and a rebuild.

## Adding a platform

Sponge, Minestom, a newer Forge, a custom server: the recipe is the same every time.

### 1. Know your platform's primitives

Before writing code, find these in the target API:

| You need | What to look for |
|---|---|
| **Send raw bytes on a plugin channel to one player** | `sendPluginMessage`, `sendData`, `CustomPacketPayload`, `PluginMessage` |
| **Receive raw bytes from one player on that channel** | a plugin message listener or payload handler that gives you the player and the bytes |
| **Know when the client registered the channel** | an event for `minecraft:register`, or a query like `hasChannel(player)` you can poll after login |
| **Know when a player left** | disconnect / quit event |

If the platform has no channel-registered event, copy the tick-poll from the NeoForge module: remember the player on login, check the channel query once per tick, give up after 10 s.

### 2. Create the module

```
myplatform/
  build.gradle.kts
  src/main/java/gg/norisk/serverapi/myplatform/NrcServerApiMyPlatform.java
  src/main/resources/<platform manifest>
```

`build.gradle.kts`, the same shape as every shipped module:

```kotlin
plugins {
    alias(libs.plugins.shadow)
}

val shade: Configuration by configurations.creating

dependencies {
    compileOnly(libs.myplatform)
    api(project(":core"))
    shade(project(":core"))
}

tasks.shadowJar {
    archiveClassifier = ""
    configurations = listOf(shade)
    relocate("com.fasterxml.jackson", "gg.norisk.serverapi.libs.jackson")
    relocate("org.msgpack", "gg.norisk.serverapi.libs.msgpack")
}

tasks.jar { archiveClassifier = "thin" }

tasks.assemble { dependsOn(tasks.shadowJar) }
```

Add `myplatform` to `include(...)` in `settings.gradle.kts` and every version to `gradle/libs.versions.toml`. Only `core` goes into the `shade` configuration, never the platform API. Relocating Jackson and MessagePack keeps them from colliding with copies other plugins ship.

### 3. Write the adapter

```java
public final class NrcServerApiMyPlatform implements Platform {

    private final NoRiskServerApi api = NoRiskServerApi.create(this);

    public void onEnable() {
        registerChannel(NoRiskServerApi.CHANNEL);
        onChannelRegistered((player, channel) -> {
            if (NoRiskServerApi.CHANNEL.equals(channel)) api.handleChannelRegistered(player.uuid());
        });
        onPluginMessage((player, channel, bytes) -> {
            if (NoRiskServerApi.CHANNEL.equals(channel)) api.handleMessage(player.uuid(), bytes);
        });
        onQuit(player -> api.handleQuit(player.uuid()));
    }

    @Override
    public void send(UUID uuid, byte[] data) {
        MyPlayer player = server.player(uuid);
        if (player != null) player.sendPluginMessage(NoRiskServerApi.CHANNEL, data);
    }
}
```

Rules the adapter must keep:

- **Call `create` exactly once** per server process. `NoRiskServerApi.get()` returns that instance to every other plugin.
- **Never decode bytes yourself.** Hand them to `handleMessage` unchanged. Core validates, decodes, routes and logs malformed input.
- **Forward `handleChannelRegistered` only for `nrc:server_api`.** Other channels are none of our business.
- **`send` must be a no-op for offline players**, not an exception. Core may still hold a reference for a few ticks after quit.
- **Don't buffer, retry or reorder.** The protocol assumes plugin-message ordering.

### 4. Manifest

Declare the plugin/mod with authors `S42yt, MrKavatch, NoRiskClient`, server side only where the platform has the concept, and no dependencies beyond the platform itself.

### 5. Verify

There is no live-server test in the repo, so check by hand with a NoRisk Client:

1. Join. The server log should stay silent (no warning means the handshake was accepted).
2. From another plugin run `NoRiskServerApi.get().players()` and confirm the player is listed.
3. Send a `ToastPacket`. It should appear on the client.
4. Join with an old client build. The server log should show the `Rejected … unsupported protocol` warning once.

Then add a row to the table at the top of this page and a line to `docs/llms.txt`.
