# AGENTS.md

Guidance for AI coding agents working in this repository. Humans: read `docs/` instead.

## What this is

Server-side library so Minecraft servers can talk to NoRisk Client players. Pure-Java core + thin platform adapters (Bukkit, Velocity, BungeeCord, Fabric, NeoForge, Forge). Wire format MessagePack over plugin channel `nrc:server_api`. Protocol version 1, API version 1.0.0. Full protocol and API reference: `docs/llms.txt` (start here), then `docs/protocol.md`, `docs/packets.md`, `docs/api.md`.

## Hard rules

- **No comments in code.** Names must carry the meaning. Javadoc on public packet records is the one allowed exception.
- **No `Co-Authored-By` or any co-author trailer in commits.**
- **Every dependency version goes in `gradle/libs.versions.toml`.** Never inline a version in a build script.
- Core (`core/`) must not import anything from Minecraft, Bukkit, Velocity, Bungee or Fabric. Platform code goes in its module.
- Packets are Java records implementing `Packet`, registered once in `PacketRegistry`. Adding a field is backwards compatible; renaming or changing the envelope requires bumping `PROTOCOL_VERSION`.
- Authors are `S42yt`, `MrKavatch`, `NoRiskClient` in every manifest (`plugin.yml`, `bungee.yml`, `@Plugin`, `fabric.mod.json`, POM).

## Layout

```
core/       NoRiskServerApi, NrcPlayer, Platform, internal/*, packet/{PacketCodec,PacketRegistry,s2c,c2s,model,protocol}
bukkit/     NrcServerApiBukkit          plugin.yml
velocity/   NrcServerApiVelocity        @Plugin annotation
bungeecord/ NoRiskBungeeApi, NrcBungeePlayer, NrcServerApiBungee bungee.yml
fabric/     NrcServerApiFabric          fabric.mod.json      (Java 21, built on 1.21.11, remapped to intermediary, runs 1.21+)
neoforge/   NrcServerApiNeoForge        neoforge.mods.toml   (Java 21, NeoForge 21.11, mojmap, tick-polls hasChannel)
forge/      NrcServerApiForge           mods.toml            (Java 21, Forge 1.21.10, mojmap, tick-polls isRemotePresent)
docs/       docsify site, plain .md, llms.txt
```

## Adding a packet

1. Record in `core/src/main/java/gg/norisk/serverapi/packet/s2c` or `c2s`, `implements Packet`.
2. `register("wire_id", MyPacket.class)` in `PacketRegistry`'s static block.
3. Document it in `docs/packets.md` and list it in `docs/llms.txt`.
4. Extend `NoRiskServerApiTest` if it changes handshake or request/response behaviour.

## Adding a platform

Implement `Platform` (`send`), call `NoRiskServerApi.create(this)` (or expose platform developer facades like `NoRiskBungeeApi`), forward channel-register / message / quit events. Template in `docs/platforms.md#adding-a-platform`. Shade core + libs, relocate `com.fasterxml.jackson` and `org.msgpack` to `gg.norisk.serverapi.libs.*`.

## Build & test

```bash
./gradlew :core:test    # protocol tests, fast
./gradlew build         # everything, Fabric downloads Minecraft on first run
```
