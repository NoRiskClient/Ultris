# NoRisk Client Server API

Loader- and version-independent library for talking to [NoRisk Client](https://norisk.gg) players from Paper, Spigot, Velocity, BungeeCord, Fabric, NeoForge and Forge servers. MessagePack over the `nrc:server_api` plugin channel, protocol `1`, API `1.0.0`.

**Docs:** [`docs/`](docs/README.md) as plain Markdown, or open `docs/index.html` (GitHub Pages ready) for the rendered site. AI agents: [`docs/llms.txt`](docs/llms.txt), [`AGENTS.md`](AGENTS.md).

```java
NoRiskServerApi api = NoRiskServerApi.get();
api.onJoin(player -> player.send(new ToastPacket(false, "Welcome", "Enjoy", true, player.uuid(), ToastType.SUCCESS)));
api.player(uuid).ifPresent(p -> p.request(new InputbarPacket("Name?", "", 16), InputbarResponsePacket.class)
        .thenAccept(r -> System.out.println(r.input())));
```

| Module | Artifact | For |
|---|---|---|
| core | `gg.norisk:nrc-server-api-core` | compile against this, never shade |
| bukkit | `nrc-server-api-bukkit-<v>.jar` | Paper, Spigot, Purpur, … |
| velocity | `nrc-server-api-velocity-<v>.jar` | Velocity 3.x |
| bungeecord | `nrc-server-api-bungeecord-<v>.jar` | BungeeCord, Waterfall |
| fabric | `nrc-server-api-fabric-<v>.jar` | Fabric 1.21+, one jar for all versions |
| neoforge | `nrc-server-api-neoforge-<v>.jar` | NeoForge 1.21.11+ |
| forge | `nrc-server-api-forge-<v>.jar` | Forge 1.21.10+ |

```bash
./gradlew build
```

Authors: S42yt, MrKavatch, NoRiskClient · License: see [LICENSE](LICENSE)
