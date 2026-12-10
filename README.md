# Ultris - NoRiskClient Server API
### _/ˈʌl.trɪs/ · "UL-triss" · "beyond"_

Loader- and version-independent library for talking to [NoRisk Client](https://norisk.gg) players from Paper, Spigot, Velocity, BungeeCord, Fabric, NeoForge and Forge servers. MessagePack over the `ultris:nrc` plugin channel, protocol `1`, API `1.0.0`.

**Docs:** [`docs/`](docs/README.md) as plain Markdown, or open `docs/index.html` for the rendered site. AI agents: [`docs/llms.txt`](docs/llms.txt), [`AGENTS.md`](AGENTS.md).

```java
UltrisBukkitApi api = UltrisBukkitApi.get();
api.getNrc(player).thenAccept(opt -> opt.ifPresent(nrc ->
        nrc.request(new InputbarPacket("Name?", "", 16), InputbarResponsePacket.class)
                .thenAccept(reply -> player.sendMessage(reply.input()))));
```

Every adapter ships a `Ultris<Platform>Api` with native player types. `UltrisApi` in core is the shared UUID-based engine underneath.

| Module | Artifact | For |
|---|---|---|
| core | `gg.norisk:Ultris_NRC-core` | shared engine, packets, codec, never shade |
| bukkit | `Ultris_NRC-bukkit-<v>.jar` | Paper, Spigot, Purpur, `UltrisBukkitApi` |
| velocity | `Ultris_NRC-velocity-<v>.jar` | Velocity 3.x, `UltrisVelocityApi` |
| bungeecord | `Ultris_NRC-bungeecord-<v>.jar` | BungeeCord, Waterfall, `UltrisBungeeApi` |
| fabric | `Ultris_NRC-fabric-<v>.jar` | Fabric 1.21+, one jar for all versions, `UltrisFabricApi` |
| neoforge | `Ultris_NRC-neoforge-<v>.jar` | NeoForge 1.21.11+, `UltrisNeoForgeApi` |
| forge | `Ultris_NRC-forge-<v>.jar` | Forge 1.21.10+, `UltrisForgeApi` |

```bash
./gradlew build
```

Authors: S42yt, MrKavatch, NoRiskClient · License: see [LICENSE](LICENSE)
