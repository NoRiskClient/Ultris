<div class="masthead">
  <img src="assets/logo.png" alt="NoRisk Client">
  <div>
    <p class="eyebrow">nrc-server-api</p>
    <h1>NoRisk Client Server API</h1>
    <p class="tagline">Talk to NoRisk Client players from your Minecraft server. One core library, one adapter per platform, one binary protocol.</p>
  </div>
</div>

<dl class="spec">
  <div><dt>channel</dt><dd>nrc:server_api</dd></div>
  <div><dt>protocol</dt><dd>1</dd></div>
  <div><dt>api version</dt><dd>1.0.0 <small>protocol.major.minor</small></dd></div>
  <div><dt>wire format</dt><dd><a href="https://msgpack.org">MessagePack</a></dd></div>
  <div><dt>java</dt><dd>17+ <small>mod loaders 21+</small></dd></div>
  <div><dt>license</dt><dd>GPL-3.0</dd></div>
</dl>

## What you get

- **Handshake**: server announces its protocol, client replies with its metadata, server accepts or rejects with a readable warning.
- **Packets**: toasts, action-wheel entries, gamemode override, module deactivation, input prompts with typed responses.
- **Request / response**: `player.request(new InputbarPacket(...), InputbarResponsePacket.class)` returns a `CompletableFuture`.
- **Platform APIs**: `NoRiskBukkitApi`, `NoRiskVelocityApi`, `NoRiskBungeeApi`, `NoRiskFabricApi`, `NoRiskNeoForgeApi` and `NoRiskForgeApi` speak the native player type of each platform. `NoRiskServerApi` underneath is shared and UUID based.

## Modules

| Artifact | Runs on | Notes |
|---|---|---|
| `nrc-server-api-core` | anywhere | Pure Java, no server dependency. `NoRiskServerApi`, packets, codec. |
| `nrc-server-api-bukkit` | Paper, Spigot, Purpur, Folia… | `NoRiskBukkitApi`, one jar for every Bukkit fork. |
| `nrc-server-api-velocity` | Velocity 3.x | `NoRiskVelocityApi` |
| `nrc-server-api-bungeecord` | BungeeCord, Waterfall | `NoRiskBungeeApi` |
| `nrc-server-api-fabric` | Fabric 1.21+ | `NoRiskFabricApi`, one jar for all versions, dedicated server only. |
| `nrc-server-api-neoforge` | NeoForge 1.21.11+ | `NoRiskNeoForgeApi`, dedicated server only. |
| `nrc-server-api-forge` | Forge 1.21.10+ | `NoRiskForgeApi`, dedicated server only. |

## Sixty second example

```java
NoRiskBukkitApi api = NoRiskBukkitApi.get();

api.onJoin(nrc -> nrc.send(new ToastPacket(
        "Welcome " + nrc.player().getName(), "Enjoy your stay", true, false, nrc.uuid(), ToastType.SUCCESS)));

api.on(InputbarResponsePacket.class, (nrc, response) -> {
    if (!response.canceled()) getLogger().info(nrc.player().getName() + " typed " + response.input());
});
```

Continue with [Getting Started](getting-started.md).
