# Getting Started

## 1. Install the platform plugin

Drop the jar for your platform into `plugins/` (or `mods/` on Fabric). It registers the `nrc:server_api` channel, runs the handshake and exposes `NoRiskServerApi` to other plugins.

| Platform | Jar |
|---|---|
| Paper / Spigot / any Bukkit fork | `nrc-server-api-bukkit-<version>.jar` |
| Velocity | `nrc-server-api-velocity-<version>.jar` |
| BungeeCord / Waterfall | `nrc-server-api-bungeecord-<version>.jar` |
| Fabric 1.21+ | `nrc-server-api-fabric-<version>.jar` (needs Fabric API) |
| NeoForge 1.21.11+ | `nrc-server-api-neoforge-<version>.jar` |
| Forge 1.21.10+ | `nrc-server-api-forge-<version>.jar` |

## 2. Depend on `core` or platform API

Only compile against `core` (or the platform module like `bungeecord` if you are writing a BungeeCord plugin). **Never shade it**, the platform plugin already ships it and shares the classes with you.

<!-- tabs:start -->

#### **Gradle (Kotlin DSL) - Core**

```kotlin
repositories {
    maven("https://maven.norisk.gg/repository/norisk-production/")
}

dependencies {
    compileOnly("gg.norisk:nrc-server-api-core:1.0.0")
}
```

#### **Gradle (Kotlin DSL) - BungeeCord**

```kotlin
repositories {
    maven("https://maven.norisk.gg/repository/norisk-production/")
}

dependencies {
    compileOnly("gg.norisk:nrc-server-api-bungeecord:1.0.0")
}
```

#### **Gradle (Groovy)**

```groovy
repositories {
    maven { url 'https://maven.norisk.gg/repository/norisk-production/' }
}

dependencies {
    compileOnly 'gg.norisk:nrc-server-api-core:1.0.0'
}
```

#### **Maven**

```xml
<repository>
    <id>norisk</id>
    <url>https://maven.norisk.gg/repository/norisk-production/</url>
</repository>

<dependency>
    <groupId>gg.norisk</groupId>
    <artifactId>nrc-server-api-core</artifactId>
    <version>1.0.0</version>
    <scope>provided</scope>
</dependency>
```

<!-- tabs:end -->

Declare the load order so the API plugin is enabled before yours:

<!-- tabs:start -->

#### **paper-plugin.yml**

```yaml
name: MyPlugin
version: "1.0.0"
main: com.example.MyPlugin
api-version: "1.21"
dependencies:
  server:
    NoRiskClientServerAPI:
      load: BEFORE
      required: true
      join-classpath: true
```

#### **plugin.yml (Spigot / Paper)**

```yaml
name: MyPlugin
version: "1.0.0"
main: com.example.MyPlugin
api-version: "1.13"
depend: [ NoRiskClientServerAPI ]
```

<!-- tabs:end -->

```java
// Velocity
@Plugin(id = "myplugin", dependencies = { @Dependency(id = "nrc-server-api") })
```

```yaml
# bungee.yml
depends: [ NoRiskClientServerAPI ]
```

```json
// fabric.mod.json
"depends": { "nrc-server-api": "*" }
```

```toml
# neoforge.mods.toml / mods.toml
[[dependencies.mymod]]
modId = "nrc_server_api"
type = "required"
versionRange = "[1.0,)"
ordering = "AFTER"
side = "SERVER"
```

## 3. Use it

### Core / Bukkit Example

```java
NoRiskServerApi api = NoRiskServerApi.get();

api.onJoin(player -> {
    HandshakeResponsePacket meta = player.handshake();
    getLogger().info(player.uuid() + " joined with NRC " + meta.clientVersion() + " on " + meta.loader());
});

api.player(uuid).ifPresent(player -> player.send(new GamemodePacket("Bedwars")));

api.player(uuid).ifPresent(player ->
    player.request(new InputbarPacket("Team name", "Enter a name", 16), InputbarResponsePacket.class)
          .thenAccept(response -> { if (!response.canceled()) rename(response.input()); }));
```

### BungeeCord Example

```java
NoRiskBungeeApi api = NoRiskBungeeApi.get();

api.onJoin(player -> {
    ProxiedPlayer proxied = player.player();
    getLogger().info(proxied.getName() + " joined with protocol version " + player.protocolVersion());
    player.send(new ToastPacket(false, "Welcome", "Connected to proxy", true, player.uuid(), ToastType.SUCCESS));
});

api.player(proxiedPlayer).ifPresent(player -> player.send(new GamemodePacket("Lobby")));
```

`NoRiskServerApi.get()` and `NoRiskBungeeApi.get()` throw `IllegalStateException` if the platform plugin is missing. Everything you need is in [Java API](api.md).

## Threading

Handlers run on the thread that delivered the plugin message:

| Platform | Thread |
|---|---|
| Bukkit | main server thread |
| Fabric | server thread |
| NeoForge / Forge | server thread |
| Velocity | event executor |
| BungeeCord | netty I/O thread |

`request(...)` futures complete on the same thread the response arrived on. Hop to your platform's scheduler before touching game state on proxies.
