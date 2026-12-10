# Architecture

## How it is loader and version independent

The core library **touches nothing from Minecraft**. It depends only on standard Java and a MessagePack library. Everything Minecraft-specific is behind a clean single-method outbound SPI adapter, and logging goes through `java.util.logging` so no logging library is shipped.

```mermaid
flowchart TD
    subgraph plugins["Your Plugins"]
        P1["Platform-specific plugins and mods"]
        P2["Platform-neutral code"]
    end

    subgraph devapi["Platform APIs"]
        PAPI["UltrisBukkitApi · UltrisVelocityApi · UltrisBungeeApi<br/>UltrisFabricApi · UltrisNeoForgeApi · UltrisForgeApi"]
    end

    subgraph core["ultris-core (Pure Java 17)"]
        API[UltrisApi Facade]
        NP[NrcPlayer]
        CODEC["VersionedPacketCodec<br/>MessagePack"]
        REG[PacketRegistry]
        SESS[SessionManager]
        REQ[RequestTracker]
        DISP[PacketDispatcher]
        HAND[HandshakeHandler]
    end

    subgraph platform["Platform Outbound SPI"]
        PLAT[["Platform<br/>send(uuid, bytes)"]]
    end

    subgraph adapters["Platform Modules & Listeners"]
        B[bukkit]
        V[velocity]
        BC[bungeecord]
        F[fabric]
        NF[neoforge]
        FO[forge]
    end

    P1 --> PAPI
    PAPI --> API & NP
    P2 --> API
    API --> SESS & REQ & DISP & HAND & CODEC & REG
    API -. calls .-> PLAT
    B & V & BC & F & NF & FO -- implements --> PLAT
    B & V & BC & F & NF & FO -- events --> API
```

### Modular Core Architecture

The core is structured into focused subsystem managers behind the `UltrisApi` facade:
- **`SessionManager`**: Manages active `NrcPlayer` instances and join/quit lifecycle listeners safely using thread-safe collections (`ConcurrentHashMap`, `CopyOnWriteArrayList`).
- **`RequestTracker`**: Coordinates asynchronous request-response correlation IDs and timeouts.
- **`PacketDispatcher`**: Dispatches canonical packet records to registered listeners with exception isolation.
- **`HandshakeHandler`**: Sends `handshake` when the channel is registered, validates the client's `handshake_response`, and rejects unsupported protocol versions with a log warning.
- **`VersionedPacketCodec`**: Decodes wire MessagePack envelopes to canonical domain packet records based on the player's negotiated `ProtocolVersion`.

### Loader independence

- Plugin messages (`CustomPayload`) exist on **every** server implementation and every proxy. They are the only Minecraft feature the API relies on.
- `Platform` is the outbound adapter: `send(UUID, byte[])`. A platform module implements it and pushes incoming events into the core. That is the entire surface between core and Minecraft.
- Core is compiled for Java 17 with no Minecraft, Bukkit, Velocity or Fabric class on its classpath, so it can never break when one of them changes.

### Version independence

Version independence works at three layers. Each one is independent of the others, so a break in one never spreads.

**1. The wire.** Payloads are MessagePack maps with string keys, not Minecraft's `FriendlyByteBuf` layout. Vanilla only sees an opaque byte array on a named channel. The bytes are identical on 1.8.9 and 26.x.

**2. Core.** No Minecraft class on the classpath. Cannot break on a Minecraft update by construction. Version negotiation routes envelopes through versioned codecs into canonical domain records.

**3. Adapters.** Each adapter is bound to its *platform API*, and how far that reaches depends on the platform:

| Adapter | Bound to | Range from one jar | Why |
|---|---|---|---|
| bukkit | Bukkit API | 1.13 to latest | The calls used have not changed since 1.7. Compiled against 1.20.4 so Java 17 servers still load it. |
| velocity | Velocity API 3 | all Velocity 3.x | Proxy API, no Minecraft version involved. |
| bungeecord | Bungee API | all | Proxy API, handles both modern and legacy register tags. |
| fabric | intermediary names | 1.21 to latest | Loom remaps to intermediary, which survives Mojang renames such as `ResourceLocation` to `Identifier`. Six Minecraft members used, all stable since 1.21. |
| neoforge | Mojang names | 1.21.11 to latest | NeoForge runs with Mojang names, so a class rename breaks the jar. `Identifier` exists from 1.21.11. |
| forge | Mojang names | 1.21.10 until the `Identifier` rename lands in Forge | Same as NeoForge, one line to update when it happens. |

The protocol itself is negotiated in the handshake through `PROTOCOL_VERSION` and `SUPPORTED_PROTOCOL_VERSIONS`, so an old client and a new server always know where they stand instead of failing on a broken packet.

### Why MessagePack

- Binary, compact, schema-less, one map per packet.
- Field names on the wire, so adding a field never breaks older peers.
- Libraries for every language the client side might use (Kotlin/JVM, Rust, TypeScript).
- Trivially inspectable in debugging compared to hand-rolled byte layouts.

## Repository layout

```
core/        UltrisApi, NrcPlayer, Platform, internal/*, packet/*      pure Java
bukkit/      UltrisBukkit, UltrisBukkitApi, NrcBukkitPlayer, internal/* shaded jar
velocity/    UltrisVelocity, UltrisVelocityApi, NrcVelocityPlayer       shaded jar
bungeecord/  UltrisBungee, UltrisBungeeApi, NrcBungeePlayer             shaded jar
fabric/      common/ shared source, 1.20.1/ and 1.20.5/ add FabricTransport   remapped, shaded
neoforge/    common/ shared source, 1.21.1/ and 1.21.11/ add RawPayload      shaded
forge/       common/ shared API, 1.20.1/ and 1.21.10/ add networking      shaded, 1.20.1 reobfuscated to SRG
example/     UltrisExamplePlugin, Paper plugin with /nrcapi                      thin jar
docs/        this site (docsify, plain .md)  + llms.txt
gradle/libs.versions.toml   every dependency version in one place
```

## Build

```bash
./gradlew build              # all modules → */build/libs
./gradlew publish            # to maven.norisk.gg, needs NORISK_NEXUS_USERNAME / _PASSWORD
```

Jars land in `<module>/build/libs/ultris-<module>-<v>.jar`, loader jars in `<loader>/<mc>/build/libs/ultris-<loader>-<mc>-<v>.jar`. The `-thin` and `-dev-all` variants are intermediate outputs, ship the plain one.
