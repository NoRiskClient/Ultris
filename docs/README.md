<div class="masthead">
  <img src="assets/logo.png" alt="NoRisk Client">
  <div>
    <p class="eyebrow">ultris</p>
    <h1>NoRisk Client Server API</h1>
    <p class="tagline">Talk to NoRisk Client players from your Minecraft server. One core library, one adapter per platform, one binary protocol.</p>
  </div>
</div>

<dl class="spec">
  <div><dt>channel</dt><dd>ultris:nrc</dd></div>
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
- **Platform APIs**: `UltrisBukkitApi`, `UltrisVelocityApi`, `UltrisBungeeApi`, `UltrisFabricApi`, `UltrisNeoForgeApi` and `UltrisForgeApi` speak the native player type of each platform. `UltrisApi` underneath is shared and UUID based.

## Modules

| Artifact | Runs on | Notes |
|---|---|---|
| `ultris-core` | anywhere | Pure Java, no server dependency. `UltrisApi`, packets, codec. |
| `ultris-bukkit` | Paper, Spigot, Purpur, Folia… | `UltrisBukkitApi`, one jar for every Bukkit fork. |
| `ultris-velocity` | Velocity 3.x | `UltrisVelocityApi` |
| `ultris-bungeecord` | BungeeCord, Waterfall | `UltrisBungeeApi` |
| `ultris-fabric-1.20.1`, `ultris-fabric-1.20.5` | Fabric 1.20.1 to 1.20.4, 1.20.5+ | `UltrisFabricApi`, dedicated server only. |
| `ultris-neoforge-1.21.1`, `ultris-neoforge-1.21.11` | NeoForge 1.21.1 to 1.21.10, 1.21.11+ | `UltrisNeoForgeApi`, dedicated server only. |
| `ultris-forge-1.20.1`, `ultris-forge-1.21.10` | Forge 1.20.1, 1.21.10+ | `UltrisForgeApi`, dedicated server only. |

## Sixty second example

```java
UltrisBukkitApi api = UltrisBukkitApi.get();

api.on(InputbarResponsePacket.class, (nrc, response) -> {
    if (!response.canceled()) getLogger().info(nrc.player().getName() + " typed " + response.input());
});
```

Continue with [Getting Started](getting-started.md).
