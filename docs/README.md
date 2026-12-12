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

- **Handshake**: the server announces its protocol, the client answers with its metadata, the server accepts or logs a warning.
- **Packets**: toasts, prompts, screens, action wheel, markers, waypoints, borders, glow, teams, cooldowns, NPC cosmetics, module locks, server rules, anticheat reports. See [Packets](packets.md).
- **Request / response**: `nrc.request(new InputbarPacket(...), InputbarResponsePacket.class)` returns a `CompletableFuture`.
- **Platform APIs** with native player types for Bukkit (Paper, Spigot, Purpur, Folia), Velocity, BungeeCord (Waterfall), Fabric, NeoForge and Forge. Mod loader adapters are dedicated server only. `ultris-core` underneath is pure Java and UUID based.

## Sixty second example

```java
UltrisBukkitApi api = UltrisBukkitApi.get();

api.on(InputbarResponsePacket.class, (nrc, response) -> {
    if (!response.canceled()) getLogger().info(nrc.player().getName() + " typed " + response.input());
});
```

Continue with [Getting Started](getting-started.md).
