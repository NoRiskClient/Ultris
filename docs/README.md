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
- **Platform independence**: the same `NoRiskServerApi` on Paper, Spigot, Velocity, BungeeCord, Fabric, NeoForge and Forge. Adding another platform is one class.

## Modules

| Artifact | Runs on | Notes |
|---|---|---|
| `nrc-server-api-core` | anywhere | Pure Java, no server dependency. Compile against this. |
| `nrc-server-api-bukkit` | Paper, Spigot, Purpur, Folia… | One jar for every Bukkit fork. |
| `nrc-server-api-velocity` | Velocity 3.x | |
| `nrc-server-api-bungeecord` | BungeeCord, Waterfall | |
| `nrc-server-api-fabric` | Fabric 1.21+ | One jar for all versions, dedicated server only. |
| `nrc-server-api-neoforge` | NeoForge 1.21.11+ | Dedicated server only. |
| `nrc-server-api-forge` | Forge 1.21.10+ | Dedicated server only. |

## Sixty second example

```java
NoRiskServerApi api = NoRiskServerApi.get();

api.onJoin(player -> player.send(new ToastPacket(
        false, "Welcome", "Enjoy your stay", true, player.uuid(), ToastType.SUCCESS)));

api.on(InputbarResponsePacket.class, (player, response) -> {
    if (!response.canceled()) getLogger().info(player.uuid() + " typed " + response.input());
});
```

Continue with [Getting Started](getting-started.md).
