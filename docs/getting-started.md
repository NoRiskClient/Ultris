# Getting Started

## 1. Install the adapter

Drop the jar for your platform into `plugins/` or `mods/`. It registers the `ultris:nrc` channel, runs the handshake and exposes the API to other plugins.

| Platform | Jar | Needs |
|---|---|---|
| Paper, Spigot, any Bukkit fork | `ultris-bukkit-<version>.jar` | Java 17+ |
| Velocity 3.x | `ultris-velocity-<version>.jar` | Java 17+ |
| BungeeCord, Waterfall | `ultris-bungeecord-<version>.jar` | Java 17+ |
| Fabric 1.20.1 to 1.20.4 | `ultris-fabric-1.20.1-<version>.jar` | Fabric API, Java 17 |
| Fabric 1.20.5+ | `ultris-fabric-1.20.5-<version>.jar` | Fabric API, Java 21 |
| NeoForge 1.21.1 to 1.21.10 | `ultris-neoforge-1.21.1-<version>.jar` | Java 21 |
| NeoForge 1.21.11+ | `ultris-neoforge-1.21.11-<version>.jar` | Java 21 |
| Forge 1.20.1 | `ultris-forge-1.20.1-<version>.jar` | Java 17 |
| Forge 1.21.10+ | `ultris-forge-1.21.10-<version>.jar` | Java 21 |

## 2. Depend on the module for your platform

Compile against the adapter module of your platform. It pulls `core` in transitively. **Never shade any of it**, the adapter jar already ships and shares the classes.

<!-- tabs:start -->

#### **Gradle (Kotlin DSL)**

```kotlin
repositories {
    maven("https://maven.norisk.gg/repository/norisk-production/")
}

dependencies {
    compileOnly("gg.norisk:ultris-bukkit:1.0.0")
}
```

#### **Gradle (Groovy)**

```groovy
repositories {
    maven { url 'https://maven.norisk.gg/repository/norisk-production/' }
}

dependencies {
    compileOnly 'gg.norisk:ultris-bukkit:1.0.0'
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
    <artifactId>ultris-bukkit</artifactId>
    <version>1.0.0</version>
    <scope>provided</scope>
</dependency>
```

<!-- tabs:end -->

Artifact per platform: `ultris-bukkit`, `ultris-velocity`, `ultris-bungeecord`, `ultris-fabric-<mc>`, `ultris-neoforge-<mc>`, `ultris-forge-<mc>` where `<mc>` is the lowest Minecraft version of the jar. Every loader jar of one loader exposes the same API. Platform-neutral code depends on `ultris-core` only.

## 3. Declare the load order

<!-- tabs:start -->

#### **paper-plugin.yml**

```yaml
name: MyPlugin
version: "1.0.0"
main: com.example.MyPlugin
api-version: "1.21"
dependencies:
  server:
    Ultris:
      load: BEFORE
      required: true
      join-classpath: true
```

#### **plugin.yml**

```yaml
name: MyPlugin
version: "1.0.0"
main: com.example.MyPlugin
api-version: "1.13"
depend: [ Ultris ]
```

#### **Velocity**

```java
@Plugin(id = "myplugin", dependencies = { @Dependency(id = "ultris") })
```

#### **bungee.yml**

```yaml
depends: [ Ultris ]
```

#### **fabric.mod.json**

```json
"depends": { "ultris": "*" }
```

#### **neoforge.mods.toml / mods.toml**

```toml
[[dependencies.mymod]]
modId = "ultris"
type = "required"
versionRange = "[1.0,)"
ordering = "AFTER"
side = "SERVER"
```

<!-- tabs:end -->

## 4. Use the platform API

Each adapter exposes a `Ultris<Platform>Api` whose players wrap the native player type. Bukkit shown, the others are in [Platform APIs](platform-apis.md).

```java
UltrisBukkitApi api = UltrisBukkitApi.get();

api.onJoin(nrc -> {
    Player player = nrc.player();
    HandshakeResponsePacket meta = nrc.handshake();
    getLogger().info(player.getName() + " joined with NRC " + meta.clientVersion() + " on " + meta.loader());
    nrc.send(new GamemodePacket("Bedwars"));
});

api.player(player).ifPresent(nrc ->
    nrc.request(new InputbarPacket("Team name", "Enter a name", 16), InputbarResponsePacket.class)
       .thenAccept(reply -> { if (!reply.canceled()) rename(reply.input()); }));
```

Code shared between platforms uses [`UltrisApi`](api.md) instead, which works with UUIDs.

`get()` throws `IllegalStateException` when the adapter is missing or not enabled yet, so call it from `onEnable` or later, never from a static initializer.

## 5. Threading

Handlers run on the thread that delivered the plugin message.

| Platform | Thread |
|---|---|
| Bukkit | main server thread |
| Fabric, NeoForge, Forge | server thread |
| Velocity | event executor |
| BungeeCord | netty I/O thread |

`request(...)` futures complete on the thread the reply arrived on. On proxies, hop to the scheduler before touching connection state.
