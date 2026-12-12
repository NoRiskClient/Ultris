# Architecture

## Overview

Core **touches nothing from Minecraft**. It depends on Java 17 and a MessagePack library only. Everything Minecraft-specific sits behind the one-method `Platform` interface. Logging uses `java.util.logging`, so no logging library is shipped.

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

## Core subsystems

`internal/UltrisApiImpl` implements the `UltrisApi` facade and composes:

| Class | Job |
|---|---|
| `SessionManager` | Maps UUID to accepted `NrcPlayer` sessions (`ConcurrentHashMap`). |
| `HandshakeHandler` | Sends `handshake` on channel registration, checks `handshake_response`, rejects unsupported versions with a log warning, completes pending `getNrcPlayer` futures (10 s timeout). |
| `RequestTracker` | Maps request ids to pending futures, 30 s timeout. |
| `PacketDispatcher` | Calls registered handlers per packet class, catches and logs their exceptions. |
| `PacketCodec`, `VersionedPacketCodec`, `ProtocolVersion` | Encode and decode envelopes for the session's negotiated protocol version. Only `V1` exists. |
| `ChannelPoller` | Tick poll for loaders without a channel-registered event (NeoForge, Forge). |

## Loader and version independence

- **One Minecraft feature.** Plugin messages exist on every server and proxy. They are all Ultris relies on.
- **One interface.** `Platform.send(UUID, byte[])` goes out, three hooks come in. That is the whole surface between core and Minecraft.
- **The wire.** Payloads are MessagePack maps with string keys, not Minecraft's `FriendlyByteBuf` layout. Vanilla sees an opaque byte array, identical on 1.8.9 and 26.x.
- **Core.** No Minecraft, Bukkit, Velocity or Fabric class on its classpath, so a Minecraft update cannot break it.
- **Adapters.** Each is bound to its platform API. See [version ranges](platforms.md#version-ranges).
- **The protocol** is negotiated in the [handshake](protocol.md#handshake), so an old client and a new server know where they stand instead of failing on a broken packet.

Why MessagePack: binary and compact, one map per packet, field names on the wire so new fields never break older peers, libraries for every client language (Kotlin/JVM, Rust, TypeScript), easy to inspect.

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
./gradlew publish            # to maven.norisk.gg/repository/maven-releases
```

Jars land in `<module>/build/libs/ultris-<module>-<v>.jar`, loader jars in `<loader>/<mc>/build/libs/ultris-<loader>-<mc>-<v>.jar`. Ship the plain jar, not `-thin` or `-dev-all`. `publish` reads credentials from `NORISK_NEXUS_USERNAME` / `NORISK_NEXUS_PASSWORD` or the Gradle properties `noriskMavenUsername` / `noriskMavenPassword`.
