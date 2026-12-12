# Adding a Platform

Sponge, Minestom, a new Forge or a custom server all follow the same recipe and the layout of the [shipped adapters](platforms.md). Expect six small classes.

## 1. Find the platform's primitives

| You need | What to look for |
|---|---|
| Send raw bytes on a plugin channel to one player | `sendPluginMessage`, `sendData`, `CustomPacketPayload`, `PluginMessage` |
| Receive raw bytes from one player on that channel | a plugin message listener or payload handler that hands you the player and the bytes |
| Know when the client registered the channel | an event for `minecraft:register`, or a query such as `hasChannel(player)` you can poll after login |
| Know when a player left | disconnect or quit event |

No channel-registered event? Do what NeoForge and Forge do with core's `internal.handshake.ChannelPoller`: `join(uuid)` on login, `tick(predicate)` every tick, `quit(uuid)` on leave. It gives up after 10 s.

## 2. Create the module

```
myplatform/
  build.gradle.kts
  src/main/java/gg/norisk/ultris/myplatform/
    UltrisMyPlatform.java
    UltrisMyPlatformApi.java
    NrcMyPlatformPlayer.java
    internal/MyPlatformPlatform.java
    internal/UltrisMyPlatformApiImpl.java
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
    relocate("com.fasterxml.jackson", "gg.norisk.ultris.libs.jackson")
    relocate("org.msgpack", "gg.norisk.ultris.libs.msgpack")
}

tasks.jar { archiveClassifier = "thin" }

tasks.assemble { dependsOn(tasks.shadowJar) }
```

- Add `myplatform` to `include(...)` in `settings.gradle.kts` and every version to `gradle/libs.versions.toml`.
- Only `core` goes into `shade`, never the platform API.
- Relocate Jackson and MessagePack so they never clash with copies from other plugins.
- The root build applies Lombok to every module.

## 3. The outbound side: `Platform`

```java
@RequiredArgsConstructor
public final class MyPlatformPlatform implements Platform {

    private final MyServer server;

    @Override
    public void send(UUID uuid, byte[] data) {
        if (uuid == null || data == null) return;
        MyPlayer player = server.player(uuid);
        if (player != null) player.sendPluginMessage(UltrisApi.CHANNEL, data);
    }
}
```

- Do nothing for offline players, never throw. Core may hold a session for a few ticks after quit.
- No buffering, retrying or reordering. The protocol relies on plugin message order.

## 4. The inbound side: listeners

One class per concern in `internal/listener`, each taking the `UltrisApi` in its constructor.

- Never decode bytes yourself. Pass them to `handleMessage` unchanged. Core validates, decodes, routes and logs malformed input.
- Call `handleChannelRegistered` only for `ultris:nrc`.

```java
public final class PluginMessageListener {

    private final UltrisApi api;

    public PluginMessageListener(@NonNull UltrisApi api) {
        this.api = api;
    }

    @OnEvent
    public void onChannelRegistered(ChannelRegisteredEvent event) {
        if (UltrisApi.CHANNEL.equals(event.channel())) api.handleChannelRegistered(event.player().uuid());
    }

    @OnEvent
    public void onPluginMessage(PluginMessageEvent event) {
        if (UltrisApi.CHANNEL.equals(event.channel())) api.handleMessage(event.player().uuid(), event.data());
    }
}

public final class DisconnectListener {

    private final UltrisApi api;

    public DisconnectListener(@NonNull UltrisApi api) {
        this.api = api;
    }

    @OnEvent
    public void onQuit(QuitEvent event) {
        api.handleQuit(event.player().uuid());
    }
}
```

## 5. The developer facade

Copy `UltrisBungeeApi`, `NrcBungeePlayer` and `UltrisBungeeApiImpl`, rename them and swap `ProxiedPlayer` for the native player type.

```java
public interface UltrisMyPlatformApi {

    static UltrisMyPlatformApi get() {
        return UltrisMyPlatformApiImpl.get();
    }

    CompletableFuture<Optional<NrcMyPlatformPlayer>> getNrc(MyPlayer player);
    CompletableFuture<Optional<NrcMyPlatformPlayer>> getNrc(UUID uuid);
    CompletableFuture<Boolean> isNrc(MyPlayer player);
    CompletableFuture<Boolean> isNrc(UUID uuid);
    <T extends Packet> void on(Class<T> type, BiConsumer<NrcMyPlatformPlayer, T> handler);
}
```

- `NrcMyPlatformPlayer` wraps `NrcPlayer` (`handle()`), adds `player()` for the native object and delegates `uuid`, `handshake`, `protocolVersion`, `hasNrcPlus`, `mods`, `send` and `request`. `equals` and `hashCode` use the UUID.
- The impl keeps a `static volatile` instance, has `create(coreApi)` and `get()`, and maps every core callback through the wrapper.

## 6. The entry point

```java
@Getter
@Accessors(fluent = true)
public final class UltrisMyPlatform extends MyPluginBase {

    private UltrisApi coreApi;
    private UltrisMyPlatformApi api;

    @Override
    public void onEnable() {
        coreApi = UltrisApi.create(new MyPlatformPlatform(server()));
        api = UltrisMyPlatformApiImpl.create(coreApi);
        registerChannel(UltrisApi.CHANNEL);
        registerListener(new PluginMessageListener(coreApi));
        registerListener(new DisconnectListener(coreApi));
    }

    @Override
    public void onDisable() {
        unregisterChannel(UltrisApi.CHANNEL);
        unregisterListeners();
    }
}
```

Call `create` exactly once per server process. `UltrisApi.get()` and your facade's `get()` then return these instances to every plugin.

## 7. Manifest and docs

- Manifest: authors `S42yt, MrKavatch, NoRiskClient`, server side only where the platform has the concept, no dependencies beyond the platform.
- Docs: rows in [Shipped Adapters](platforms.md) and [Platform APIs](platform-apis.md), a line in `docs/llms.txt`.
- [Verify by hand](platforms.md#verifying-an-adapter-by-hand).
