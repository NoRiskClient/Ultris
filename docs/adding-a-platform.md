# Adding a Platform

Sponge, Minestom, a new Forge, a custom server: the recipe is the same every time and follows the layout every shipped adapter uses. Budget six small classes.

## 1. Find the platform's primitives

| You need | What to look for |
|---|---|
| Send raw bytes on a plugin channel to one player | `sendPluginMessage`, `sendData`, `CustomPacketPayload`, `PluginMessage` |
| Receive raw bytes from one player on that channel | a plugin message listener or payload handler that hands you the player and the bytes |
| Know when the client registered the channel | an event for `minecraft:register`, or a query such as `hasChannel(player)` you can poll after login |
| Know when a player left | disconnect or quit event |

No channel-registered event? Copy the tick poll from the NeoForge adapter: remember the player on login, check the query once per tick, give up after 10 s.

## 2. Create the module

```
myplatform/
  build.gradle.kts
  src/main/java/gg/norisk/serverapi/myplatform/
    NrcServerApiMyPlatform.java
    NoRiskMyPlatformApi.java
    NrcMyPlatformPlayer.java
    internal/MyPlatformPlatform.java
    internal/NoRiskMyPlatformApiImpl.java
    internal/listener/...
  src/main/resources/<platform manifest>
```

`build.gradle.kts`, the same shape as every shipped module:

```kotlin
plugins {
    alias(libs.plugins.shadow)
}

val shade: Configuration by configurations.creating

dependencies {
    compileOnly(libs.myplatform)
    api(project(":core"))
    shade(project(":core"))
}

tasks.shadowJar {
    archiveClassifier = ""
    configurations = listOf(shade)
    relocate("com.fasterxml.jackson", "gg.norisk.serverapi.libs.jackson")
    relocate("org.msgpack", "gg.norisk.serverapi.libs.msgpack")
}

tasks.jar { archiveClassifier = "thin" }

tasks.assemble { dependsOn(tasks.shadowJar) }
```

Add `myplatform` to `include(...)` in `settings.gradle.kts` and every version to `gradle/libs.versions.toml`. Only `core` goes into `shade`, never the platform API. Relocating Jackson and MessagePack keeps them from colliding with copies other plugins ship. Lombok is applied to every module by the root build.

## 3. The outbound side: `Platform`

```java
@RequiredArgsConstructor
public final class MyPlatformPlatform implements Platform {

    private final MyServer server;

    @Override
    public void send(UUID uuid, byte[] data) {
        if (uuid == null || data == null) return;
        MyPlayer player = server.player(uuid);
        if (player != null) player.sendPluginMessage(NoRiskServerApi.CHANNEL, data);
    }
}
```

Rules:

- A no-op for offline players, never an exception. Core may still hold a session for a few ticks after quit.
- No buffering, retrying or reordering. The protocol relies on plugin-message ordering.

## 4. The inbound side: listeners

One class per concern in `internal/listener`, each taking the `NoRiskServerApi` in its constructor.

```java
public final class PluginMessageListener {

    private final NoRiskServerApi api;

    public PluginMessageListener(NoRiskServerApi api) {
        this.api = Objects.requireNonNull(api, "api");
    }

    @OnEvent
    public void onChannelRegistered(ChannelRegisteredEvent event) {
        if (NoRiskServerApi.CHANNEL.equals(event.channel())) api.handleChannelRegistered(event.player().uuid());
    }

    @OnEvent
    public void onPluginMessage(PluginMessageEvent event) {
        if (NoRiskServerApi.CHANNEL.equals(event.channel())) api.handleMessage(event.player().uuid(), event.data());
    }
}

public final class DisconnectListener {

    private final NoRiskServerApi api;

    public DisconnectListener(NoRiskServerApi api) {
        this.api = Objects.requireNonNull(api, "api");
    }

    @OnEvent
    public void onQuit(QuitEvent event) {
        api.handleQuit(event.player().uuid());
    }
}
```

Rules:

- Never decode bytes yourself. Hand them to `handleMessage` unchanged. Core validates, decodes, routes and logs malformed input.
- Forward `handleChannelRegistered` only for `nrc:server_api`.

## 5. The developer facade

Copy `NoRiskBungeeApi`, `NrcBungeePlayer` and `NoRiskBungeeApiImpl`, rename, and swap `ProxiedPlayer` for the native player type. The facade is a thin mapping layer over core:

```java
public interface NoRiskMyPlatformApi {

    static NoRiskMyPlatformApi get() {
        return NoRiskMyPlatformApiImpl.get();
    }

    Optional<NrcMyPlatformPlayer> player(MyPlayer player);
    Optional<NrcMyPlatformPlayer> player(UUID uuid);
    boolean isNrcPlayer(MyPlayer player);
    boolean isNrcPlayer(UUID uuid);
    Collection<NrcMyPlatformPlayer> players();
    <T extends Packet> void on(Class<T> type, BiConsumer<NrcMyPlatformPlayer, T> handler);
    void onJoin(Consumer<NrcMyPlatformPlayer> handler);
    void onQuit(Consumer<NrcMyPlatformPlayer> handler);
}
```

`NrcMyPlatformPlayer` wraps `NrcPlayer`, adds `player()` returning the native object, and delegates `uuid`, `handshake`, `protocolVersion`, `send` and `request`. Make it a value object: `equals` and `hashCode` on the UUID.

The impl keeps a `static volatile` instance, exposes `create(coreApi)` and `get()`, and maps every core callback through the wrapper.

## 6. The entry point

```java
@Getter
@Accessors(fluent = true)
public final class NrcServerApiMyPlatform extends MyPluginBase {

    private NoRiskServerApi coreApi;
    private NoRiskMyPlatformApi api;

    @Override
    public void onEnable() {
        coreApi = NoRiskServerApi.create(new MyPlatformPlatform(server()));
        api = NoRiskMyPlatformApiImpl.create(coreApi);
        registerChannel(NoRiskServerApi.CHANNEL);
        registerListener(new PluginMessageListener(coreApi));
        registerListener(new DisconnectListener(coreApi));
    }

    @Override
    public void onDisable() {
        unregisterChannel(NoRiskServerApi.CHANNEL);
        unregisterListeners();
    }
}
```

Call `create` exactly once per server process. Both `NoRiskServerApi.get()` and your facade's `get()` return those instances to every other plugin.

## 7. Manifest and docs

- Authors `S42yt, MrKavatch, NoRiskClient`, server side only where the platform has the concept, no dependencies beyond the platform itself.
- Add a row to the tables in [Shipped Adapters](platforms.md), a section in [Platform APIs](platform-apis.md), and a line in `docs/llms.txt`.
- Verify by hand as described in [Shipped Adapters](platforms.md#verifying-an-adapter-by-hand).
