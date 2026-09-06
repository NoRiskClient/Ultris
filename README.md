# NoRisk Client Server API

Loader- and version-independent library for talking to [NoRisk Client](https://norisk.gg) players from Paper, Spigot, Velocity, BungeeCord, Fabric, NeoForge and Forge servers. MessagePack over the `nrc:server_api` plugin channel, protocol `1`, API `1.0.0`.

**Docs:** [`docs/`](docs/README.md) as plain Markdown, or open `docs/index.html` (GitHub Pages ready) for the rendered site. AI agents: [`docs/llms.txt`](docs/llms.txt), [`AGENTS.md`](AGENTS.md).

```java
NoRiskBukkitApi api = NoRiskBukkitApi.get();
api.onJoin(nrc -> nrc.send(new ToastPacket("Welcome", "Enjoy", true, false, nrc.uuid(), ToastType.SUCCESS)));
api.player(player).ifPresent(nrc -> nrc.request(new InputbarPacket("Name?", "", 16), InputbarResponsePacket.class)
        .thenAccept(reply -> player.sendMessage(reply.input())));
```

Every adapter ships a `NoRisk<Platform>Api` with native player types. `NoRiskServerApi` in core is the shared UUID-based engine underneath.

| Module | Artifact | For |
|---|---|---|
| core | `gg.norisk:nrc-server-api-core` | shared engine, packets, codec, never shade |
| bukkit | `nrc-server-api-bukkit-<v>.jar` | Paper, Spigot, Purpur, `NoRiskBukkitApi` |
| velocity | `nrc-server-api-velocity-<v>.jar` | Velocity 3.x, `NoRiskVelocityApi` |
| bungeecord | `nrc-server-api-bungeecord-<v>.jar` | BungeeCord, Waterfall, `NoRiskBungeeApi` |
| fabric | `nrc-server-api-fabric-<v>.jar` | Fabric 1.21+, one jar for all versions, `NoRiskFabricApi` |
| neoforge | `nrc-server-api-neoforge-<v>.jar` | NeoForge 1.21.11+, `NoRiskNeoForgeApi` |
| forge | `nrc-server-api-forge-<v>.jar` | Forge 1.21.10+, `NoRiskForgeApi` |

```bash
./gradlew build
```

Authors: S42yt, MrKavatch, NoRiskClient · License: see [LICENSE](LICENSE)
