# AGENTS.md

Guidance for AI coding agents working in this repository. Humans: read `docs/` instead.

## What this is

Server-side library so Minecraft servers can talk to NoRisk Client players. Pure-Java core + one adapter per platform (Bukkit, Velocity, BungeeCord, Fabric, NeoForge, Forge), each exposing a `Ultris<Platform>Api` with native player types. Wire format MessagePack over plugin channel `ultris:nrc`. Protocol version 1, API version 1.0.0. Full reference: `docs/llms.txt` (start here), then `docs/protocol.md`, `docs/packets.md`, `docs/api.md`, `docs/platform-apis.md`.

## Hard rules

- **No comments in code.** Names must carry the meaning. Javadoc on public packet records is the one allowed exception.
- **No `Co-Authored-By` or any co-author trailer in commits.**
- **Every dependency version goes in `gradle/libs.versions.toml`.** Never inline a version in a build script.
- The release version is `ultris` in `gradle/libs.versions.toml`. Bump it, merge to `main`, then run the `Release` workflow by hand: it builds `main`, tags `v<version>` and attaches the jars to a GitHub release. Pull requests and pushes to `main` are built by the `Build` workflow.
- Core (`core/`) must not import anything from Minecraft, Bukkit, Velocity, Bungee or Fabric. Platform code goes in its module.
- Packets are Java records implementing `Packet` annotated with `@NrcPacket`. Built-ins are listed in `PacketRegistry.BUILT_IN`; classpath scanning only works for `file:` URLs, so never rely on it for shipped packets. Adding a field is backwards compatible; renaming or changing the envelope requires bumping `PROTOCOL_VERSION`.
- Authors are `S42yt`, `MrKavatch`, `NoRiskClient` in every manifest (`plugin.yml`, `bungee.yml`, `@Plugin`, `fabric.mod.json`, `*.toml`, POM).
- `internal` packages are not API. Public API is everything outside them.

## Layout

```
core/       UltrisApi, NrcPlayer, Platform, internal/{UltrisApiImpl,session,request,dispatch,handshake}, packet/{PacketCodec,PacketRegistry,s2c,c2s,model,protocol}
bukkit/     UltrisBukkit, UltrisBukkitApi, NrcBukkitPlayer, internal/{BukkitPlatform,UltrisBukkitApiImpl,listener}     plugin.yml
velocity/   UltrisVelocity, UltrisVelocityApi, NrcVelocityPlayer, internal/*                                           @Plugin
bungeecord/ UltrisBungee, UltrisBungeeApi, NrcBungeePlayer, internal/*                                                 bungee.yml
fabric/     UltrisFabric, UltrisFabricApi, NrcFabricPlayer, internal/{FabricPlatform,RawPayload,listener}              fabric.mod.json   (Java 21, built on 1.21.11, intermediary, runs 1.21+)
neoforge/   UltrisNeoForge, UltrisNeoForgeApi, NrcNeoForgePlayer, internal/*                                           neoforge.mods.toml (Java 21, NeoForge 21.11, tick-polls hasChannel)
forge/      UltrisForge, UltrisForgeApi, NrcForgePlayer, internal/{ForgeChannel,ForgePlatform,...}                     mods.toml          (Java 21, Forge 1.21.10, tick-polls isRemotePresent)
example/    UltrisExamplePlugin, Paper plugin with /nrcapi exercising every packet
docs/       docsify site, plain .md, llms.txt
```

## Adding a packet

1. Record in `core/src/main/java/gg/norisk/serverapi/packet/s2c` or `c2s`, `implements Packet`, annotated `@NrcPacket`.
2. Add it to `PacketRegistry.BUILT_IN`.
3. Document it in `docs/packets.md` and list it in `docs/llms.txt`.
4. Extend `UltrisApiTest` if it changes handshake or request/response behaviour, and update the client parser in the NoRisk Client repo (`compat/serverapi/ServerApiPackets.kt`).

## Adding a platform

Follow `docs/adding-a-platform.md`: `Nrc<Platform>Player` wrapper, `Ultris<Platform>Api` + `internal/Ultris<Platform>ApiImpl` facade, `internal/<Platform>Platform` implementing `Platform`, listeners in `internal/listener`, entry point `Ultris<Platform>` calling `UltrisApi.create(platform)` exactly once. Shade core + libs, relocate `com.fasterxml.jackson` and `org.msgpack` to `gg.norisk.serverapi.libs.*`. Add the module to `settings.gradle.kts`.

## Build & test

```bash
./gradlew :core:test                                   # protocol tests, fast
./gradlew :core:build :bukkit:build :velocity:build :bungeecord:build :example:build   # light modules
./gradlew :fabric:build                                # downloads Minecraft on first run
./gradlew :neoforge:build :forge:build                 # heavy, ModDevGradle and ForgeGradle patch Minecraft on first run
```
