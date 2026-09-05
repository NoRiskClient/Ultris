# Architecture

## How it is loader and version independent

The trick is that **core touches nothing from Minecraft**. It depends only on the JDK and a MessagePack library. Everything Minecraft-specific is behind a two-method adapter.

```mermaid
flowchart LR
    subgraph plugins["Your plugins"]
        P1[Lobby plugin]
        P2[Minigame plugin]
    end
    subgraph core["nrc-server-api-core (pure Java 17)"]
        API[NoRiskServerApi]
        NP[NrcPlayer]
        CODEC["PacketCodec<br/>MessagePack"]
        REG[PacketRegistry]
        PLAT[["Platform<br/>send(uuid, bytes)<br/>warn(msg)"]]
    end
    subgraph adapters["Platform adapters (~60 lines each)"]
        B[bukkit]
        V[velocity]
        BC[bungeecord]
        F[fabric]
        X["forge / neoforge / …"]
    end
    P1 & P2 --> API
    API --> NP & CODEC & REG
    API -. calls .-> PLAT
    B & V & BC & F & X -- implements --> PLAT
    B & V & BC & F & X -- events --> API
```

### Loader independence

- Plugin messages (`CustomPayload`) exist on **every** server implementation and every proxy. They are the only Minecraft feature the API relies on.
- `Platform` is the adapter: `send(UUID, byte[])` and `warn(String)`. A platform module implements it and pushes three events into the core. That is the entire surface between core and Minecraft.
- Core is compiled for Java 17 with no Minecraft, Bukkit, Velocity or Fabric class on its classpath, so it can never break when one of them changes.

### Version independence

- The wire format is **MessagePack maps with string keys**, not Minecraft's `FriendlyByteBuf` layout. Vanilla only sees an opaque byte array, so the payload is identical on 1.8.9 and 26.x.
- No obfuscated Minecraft class is referenced from core. The Bukkit, Velocity and Bungee modules only use their stable public APIs, which have been unchanged for a decade for the parts we need (`registerIncomingPluginChannel`, `sendPluginMessage`, `PlayerRegisterChannelEvent`).
- The Fabric module is the only one bound to a Minecraft version, because Fabric has no stable plugin-message API across versions. It is 60 lines and compiled per version when needed.
- Protocol changes are explicit through `PROTOCOL_VERSION` and negotiated in the handshake, so an old client and a new server always know where they stand instead of failing on a broken packet.

### Why MessagePack

- Binary, compact, schema-less, one map per packet.
- Field names on the wire, so adding a field never breaks older peers.
- Libraries for every language the client side might use (Kotlin/JVM, Rust, TypeScript).
- Trivially inspectable in debugging compared to hand-rolled byte layouts.

## Repository layout

```
core/        NoRiskServerApi, NrcPlayer, Platform, packet/*      pure Java
bukkit/      NrcServerApiBukkit + plugin.yml                     shaded jar
velocity/    NrcServerApiVelocity                                shaded jar
bungeecord/  NrcServerApiBungee + bungee.yml                     shaded jar
fabric/      NrcServerApiFabric + fabric.mod.json                remapped, shaded
docs/        this site (docsify, plain .md)  + llms.txt
gradle/libs.versions.toml   every dependency version in one place
```

## Build

```bash
./gradlew build              # all modules + tests → */build/libs
./gradlew :core:test         # protocol tests only
./gradlew publish            # to maven.norisk.gg, needs NORISK_NEXUS_USERNAME / _PASSWORD
```

Jars: `bukkit/build/libs/nrc-server-api-bukkit-<v>.jar` (shaded), same for `velocity`, `bungeecord`; Fabric's is `fabric/build/libs/nrc-server-api-fabric-<v>.jar`.
