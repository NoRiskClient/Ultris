# Packets

Direction legend: <span class="badge s2c">S → C</span> server to client, <span class="badge c2s">C → S</span> client to server.

All Java classes live in `gg.norisk.ultris.packet.s2c` / `.c2s` / `.model`, are plain records and carry `@NrcPacket`. The wire id in the [envelope](protocol.md#envelope) is derived from the class name unless the annotation sets one.

## Lifecycle

### `handshake` <span class="badge s2c">S → C</span>

`HandshakePacket`: first message, sent when the client registers the channel.

| Field | Type | Description |
|---|---|---|
| `protocolVersion` | int | Protocol the server is running. |
| `supportedProtocolVersions` | int[] | Every protocol version the server accepts. |
| `apiVersion` | str | Full API version, e.g. `"1.0.0"`. |

### `handshake_response` <span class="badge c2s">C → S</span>

`HandshakeResponsePacket`: client metadata. Kept on `NrcPlayer.handshake()`.

| Field | Type | Description |
|---|---|---|
| `protocolVersion` | int | Protocol version the client will speak. |
| `clientVersion` | str | NoRisk Client version. |
| `minecraftVersion` | str | e.g. `"1.21.11"`, `"1.8.9"`. |
| `loader` | str | `"fabric"`, `"forge"`, `"neoforge"`, … |
| `nrcPlus` | bool | Whether the player has NoRisk Client+. `false` for clients that don't send it. Read it with `NrcPlayer.hasNrcPlus()`. |

### `ack` <span class="badge c2s">C → S</span>

`AckPacket`: empty. Generic acknowledgement a client may send as a [response](protocol.md#request--response) to a request that has no dedicated answer.

## Features

### `toast` <span class="badge s2c">S → C</span>

`ToastPacket`: notification in the top right corner.

| Field | Type | Description |
|---|---|---|
| `header` | str | Title line. |
| `content` | str | Body line. |
| `playerHead` | bool | Render a player head icon. |
| `progressBar` | bool | Show a draining progress bar. |
| `playerUUID` | str (UUID) | Whose head, may be nil. |
| `toastType` | `INFO` \| `SUCCESS` \| `ERROR` | Colour scheme. |

```java
player.send(new ToastPacket("Kill", "You eliminated Steve", true, true, steveUuid, ToastType.SUCCESS));
```

### `gamemode` <span class="badge s2c">S → C</span>

`GamemodePacket`: overrides the gamemode text the client displays (Discord RPC, friends list). Send an empty string to clear it.

| Field | Type |
|---|---|
| `gamemode` | str |

### `module_deactivate` <span class="badge s2c">S → C</span>

`ModuleDeactivatePacket`: disables client modules while on this server.

| Field | Type |
|---|---|
| `modules` | `Module[]` |

`Module` constants: `FOV_CHANGER`, `FULL_BRIGHT`, `ZOOM`, `FREE_LOOK`, `NO_FOG`, `ARROW_TRAIL`, `PACK_TWEAKS`, `ITEM_MODEL`, `AUTO_TEXT`, `ITEM_HIGHLIGHTER`, `TNT_TIMER`, `WEATHER_CHANGER`, `TIME_CHANGER`, `HEALTH_INDICATORS`, `HITBOX`, `HIT_COLOR`, `NO_HURT_CAM`, `LOW_FIRE`, `LIGHT_LEVEL`, `BLOCK_OUTLINES`, `CUSTOM_CROSSHAIR`, `SHIELD_STATUS`, `NAME_TAGS`, `WAYPOINTS`, `PINGS`, `SATURATION`, `TOGGLE_SPRINT`, `COORDINATES`, `DIRECTION_HUD`, `ARMOR_STATUS`, `POTION_STATUS`, `REACH_DISPLAY`, `COMBO_COUNTER`, `JUMP_RESET`.

```java
player.send(new ModuleDeactivatePacket(List.of(Module.FULL_BRIGHT, Module.ZOOM)));
```

### `module_activate` <span class="badge s2c">S → C</span>

`ModuleActivatePacket`: lifts the server lock from client modules again, e.g. when a minigame round ends. Each module goes back to the player's own setting, it is not switched on by force.

| Field | Type |
|---|---|
| `modules` | `Module[]` |

```java
player.send(new ModuleActivatePacket(List.of(Module.FULL_BRIGHT, Module.ZOOM)));
```

### `wheel` <span class="badge s2c">S → C</span>

`WheelPacket`: adds an entry to the client's action wheel that runs a command.

| Field | Type | Description |
|---|---|---|
| `name` | str | Label shown on the wheel. |
| `command` | str | Command executed on click, e.g. `"/spawn"`. |

Sending an entry with the same `name` replaces it. `wheel_remove` (`WheelRemovePacket(name)`) removes one entry, `wheel_reset` (`WheelResetPacket()`) removes all server entries.

### `inputbar` <span class="badge s2c">S → C</span>

`InputbarPacket`: opens a text prompt. Send it via `request(...)` to get the answer.

| Field | Type | Description |
|---|---|---|
| `header` | str | Prompt title. |
| `placeholder` | str | Grey hint text. |
| `maxLength` | int | Max characters. |

```java
player.request(new InputbarPacket("Nickname", "Type here", 16), InputbarResponsePacket.class)
      .thenAccept(r -> { if (!r.canceled()) setNick(r.input()); })
      .exceptionally(t -> { /* timeout after 30 s */ return null; });
```

### `inputbar_response` <span class="badge c2s">C → S</span>

`InputbarResponsePacket`: answer to `inputbar`, carries the request `id`.

| Field | Type | Description |
|---|---|---|
| `input` | str | What the player typed. |
| `canceled` | bool | Player closed the prompt. |

### `marker` <span class="badge s2c">S → C</span>

`MarkerPacket`: shows a vanilla beacon beam in the marker colour at a position in a dimension. Sending a marker at the same block again recolours it. Markers are removed when the player leaves the server.

| Field | Java | Wire |
|---|---|---|
| `coordinates` | `Coordinates(double x, double y, double z)` | `{ x: f64, y: f64, z: f64 }` |
| `dimension` | `Dimension` | `"OVERWORLD"` \| `"NETHER"` \| `"END"` |
| `color` | `java.awt.Color` | `{ r: int, g: int, b: int }` |

```java
player.send(new MarkerPacket(new Coordinates(100.5, 64, -20.5), Dimension.OVERWORLD, new Color(85, 212, 255)));
```

`marker_remove` (`MarkerRemovePacket(coordinates, dimension)`) removes the marker at that block, `marker_reset` (`MarkerResetPacket()`) removes all of them.

### `npc_cosmetics` <span class="badge s2c">S → C</span>

`NpcCosmeticsPacket`: dresses an NPC player entity (Citizens, FancyNpcs, …) in NoRisk cosmetics. The list replaces the NPC's whole outfit, an empty list clears it. Outfits are dropped when the player leaves the server.

| Field | Type | Description |
|---|---|---|
| `npc` | str (UUID) | UUID of the NPC player entity. |
| `cosmetics` | str[] (UUID) | Cosmetic ids from the NoRisk shop catalog. |

```java
player.send(new NpcCosmeticsPacket(npcUuid, List.of(capeId, hatId)));
```

### `npc_emote` <span class="badge s2c">S → C</span>

`NpcEmotePacket`: starts or stops a NoRisk emote on an NPC. The NPC must be loaded on the client.

| Field | Type | Description |
|---|---|---|
| `npc` | str (UUID) | UUID of the NPC player entity. |
| `emote` | str | Emote asset id, e.g. `"cow"`. |
| `playing` | bool | `true` starts, `false` stops. |

```java
player.send(new NpcEmotePacket(npcUuid, "cow", true));
```

### `installed_mods` <span class="badge s2c">S → C</span>

`InstalledModsPacket`: asks the client for every mod it has loaded. No fields. Always sent as a request, so the reply carries the same `id`. `NrcPlayer.mods()` sends it and returns a `CompletableFuture<List<InstalledMod>>` that completes with the reply, or fails after 30 seconds.

```java
nrc.mods().thenAccept(mods -> {
    if (mods.stream().anyMatch(mod -> FORBIDDEN.contains(mod.id()))) {
        Bukkit.getScheduler().runTask(plugin, () -> nrc.player().kickPlayer("Forbidden mod"));
    }
});
```

### `installed_mods_response` <span class="badge c2s">C → S</span>

`InstalledModsResponsePacket`: the client's answer to `installed_mods`.

| Field | Type | Description |
|---|---|---|
| `mods` | `InstalledMod[]` | Loaded mods. |

`InstalledMod` on the wire: `{ id: str, name: str, version: str, type: "INTERNAL" \| "EXTERNAL" }`. `INTERNAL` is bundled with the NoRisk Client, `EXTERNAL` was added by the player. An unknown `type` from a newer client decodes as `null`.

Platform-independent consumers (proxies, standalone anticheats) can depend on `ultris-core` only and call `PacketCodec.decode(bytes)` on raw `ultris:nrc` messages.

## Screens

UIs rendered by the client itself. Elements are stacked top to bottom in list order and centered, so the layout works on every GUI scale and Minecraft version.

### `screen` <span class="badge s2c">S → C</span>

`ScreenPacket`: opens a screen. Sending a screen with the id of the open one replaces it.

| Field | Type | Description |
|---|---|---|
| `id` | str | Screen id, echoed in every `screen_action`. |
| `title` | str | Title above the elements. |
| `elements` | `UiElement[]` | Top to bottom. |

`UiElement` on the wire: `{ id: str\|nil, type: "TEXT" \| "BUTTON" \| "INPUT" \| "IMAGE", text: str, color: {r,g,b}\|nil, maxLength: int, width: int, height: int }`. `text` is the line for `TEXT`, the label for `BUTTON`, the placeholder for `INPUT` and the image URL for `IMAGE`. `color` only applies to `TEXT`, `maxLength` only to `INPUT`, `width` and `height` (GUI pixels) only to `IMAGE`. Clients skip elements with an unknown or `nil` type.

`IMAGE` URLs must use `https` and point to a WebP file of at most 2 MB. The client checks the file header and shows nothing for anything else, for hosts that are an IP address or `localhost`, and while the image is still loading. The client fetches the URL itself, so the image host sees the player's IP address.

```java
player.send(ScreenPacket.builder("shop")
        .title("Shop")
        .image("https://cdn.example.com/shop-banner.webp", 200, 50)
        .text("Pick an item", new Color(255, 170, 0))
        .input("amount", "How many?", 3)
        .button("buy", "Buy")
        .button("cancel", "Cancel")
        .build());
```

### `screen_close` <span class="badge s2c">S → C</span>

`ScreenClosePacket`: closes the screen with this id, ignored if it is not open.

| Field | Type |
|---|---|
| `id` | str |

### `screen_action` <span class="badge c2s">C → S</span>

`ScreenActionPacket`: the player clicked a button or closed the screen. The screen stays open after a click until the server sends `screen_close` or a new `screen`.

| Field | Type | Description |
|---|---|---|
| `screen` | str | Screen id. |
| `element` | str | Clicked button id, nil when closed. |
| `inputs` | map&lt;str, str&gt; | Current text of every `INPUT`, keyed by element id. |
| `closed` | bool | Player closed the screen. |

```java
api.on(ScreenActionPacket.class, (player, action) -> {
    if ("shop".equals(action.screen()) && "buy".equals(action.element())) {
        buy(player, action.inputs().get("amount"));
        player.send(new ScreenClosePacket("shop"));
    }
});
```

## Glow, cooldowns, waypoints and teams

### `glow` <span class="badge s2c">S → C</span>

`GlowPacket`: outlines a player in a colour, for this client only. Sending it again changes the colour. Needs Minecraft 1.17 or newer on the client.

| Field | Type | Description |
|---|---|---|
| `player` | str (UUID) | Player that should glow. |
| `color` | `{ r, g, b }` | Outline colour. |

`glow_remove` (`GlowRemovePacket(player)`) removes one glow, `glow_reset` (`GlowResetPacket()`) removes all of them.

```java
player.send(new GlowPacket(enemy.getUniqueId(), new Color(255, 85, 85)));
```

### `cooldown` <span class="badge s2c">S → C</span>

`CooldownPacket`: shows a timer in the client's Cooldowns HUD. Sending it again with the same `id` restarts it. The player can move the HUD in the HUD editor.

| Field | Type | Description |
|---|---|---|
| `id` | str | Used to restart or remove the cooldown. |
| `name` | str | Text next to the timer. |
| `durationMillis` | int | Run time in milliseconds. |
| `icon` | str \| nil | Item id shown as icon, e.g. `"minecraft:ender_pearl"`. |

`cooldown_remove` (`CooldownRemovePacket(id)`) and `cooldown_reset` (`CooldownResetPacket()`) clear them early.

```java
player.send(new CooldownPacket("pearl", "Ender Pearl", 15_000, "minecraft:ender_pearl"));
```

### `waypoint` <span class="badge s2c">S → C</span>

`WaypointPacket`: adds a waypoint with name and distance to the client's waypoint display. Sending it again with the same `id` replaces it. Server waypoints are never saved on the client.

| Field | Type | Description |
|---|---|---|
| `id` | str | Used to replace or remove the waypoint. |
| `name` | str | Waypoint name. |
| `coordinates` | `{ x, y, z }` | Position. |
| `dimension` | `"OVERWORLD"` \| `"NETHER"` \| `"END"` | Dimension it belongs to. |
| `color` | `{ r, g, b }` | Waypoint colour. |

`waypoint_remove` (`WaypointRemovePacket(id)`) and `waypoint_reset` (`WaypointResetPacket()`) remove them.

### `team` <span class="badge s2c">S → C</span>

`TeamPacket`: replaces the player's team. Every teammate gets a coloured marker with name and distance that stays visible through walls. While a teammate is loaded the marker follows them, otherwise it stays at `location`, so resend the team to move far away teammates. An empty list clears the team.

| Field | Type | Description |
|---|---|---|
| `members` | `TeamMember[]` | `{ player: UUID, name: str, color: { r, g, b }, location: { x, y, z } \| nil }` |

```java
player.send(new TeamPacket(List.of(new TeamMember(mate.getUniqueId(), mate.getName(), new Color(85, 170, 255), null))));
```

## Rules and anticheat

### `server_rules` <span class="badge s2c">S → C</span>

`ServerRulesPacket`: rules the client enforces on this server. They are dropped when the player leaves.

| Field | Type | Description |
|---|---|---|
| `maxBrightness` | float \| nil | Highest gamma the client may use, `1.0` is vanilla "Bright". Also caps the client's fullbright. `nil` leaves it alone. |
| `disableChunkReload` | bool | Blocks F3+A. |

```java
player.send(new ServerRulesPacket(1.0, true));
```

### `packet_enrichment` <span class="badge s2c">S → C</span>

`PacketEnrichmentPacket`: turns `player_action` reports on or off for this player. Off until the server enables it.

| Field | Type | Description |
|---|---|---|
| `enabled` | bool | `true` to receive `player_action`. |

### `player_action` <span class="badge c2s">C → S</span>

`PlayerActionPacket`: sent by the client for every attack and whenever the chat or an inventory opens or closes, while `packet_enrichment` is on. Every report carries the player's state at that moment.

| Field | Type | Description |
|---|---|---|
| `action` | `"ATTACK"` \| `"CHAT_OPEN"` \| `"CHAT_CLOSE"` \| `"INVENTORY_OPEN"` \| `"INVENTORY_CLOSE"` | What happened. |
| `target` | str (UUID) \| nil | Attacked entity for `ATTACK`. |
| `reach` | float | Eye to hit point distance for `ATTACK`, otherwise `0`. |
| `position` | `{ x, y, z }` | Player position. |
| `yaw`, `pitch` | float | Head rotation in degrees. |
| `sneaking`, `sprinting` | bool | Movement state. |

```java
player.send(new PacketEnrichmentPacket(true));
api.on(PlayerActionPacket.class, (nrc, action) -> {
    if (action.action() == PlayerAction.ATTACK && action.reach() > 3.1) {
        flag(nrc, "reach " + action.reach());
    }
});
```

### `border` <span class="badge s2c">S → C</span>

`BorderPacket`: draws a coloured wall around an area, for example an arena. It only draws, movement is not blocked. Sending it again with the same `id` replaces it.

| Field | Type | Description |
|---|---|---|
| `id` | str | Used to replace or remove the border. |
| `dimension` | `"OVERWORLD"` \| `"NETHER"` \| `"END"` | Dimension it belongs to. |
| `min`, `max` | `{ x, y, z }` | Opposite corners, `y` is ignored. |
| `color` | `{ r, g, b }` | Wall colour. |

`border_remove` (`BorderRemovePacket(id)`) and `border_reset` (`BorderResetPacket()`) remove them.

## Removing things

Everything a server adds is dropped when the player leaves the server. To undo it earlier:

| Added with | Removed with |
|---|---|
| `gamemode` | `gamemode` with an empty string |
| `module_deactivate` | `module_activate` |
| `wheel` | `wheel_remove`, `wheel_reset` |
| `marker` | `marker_remove`, `marker_reset` |
| `npc_cosmetics` | `npc_cosmetics` with an empty list |
| `npc_emote` | `npc_emote` with `playing = false` |
| `screen` | `screen_close` |
| `glow` | `glow_remove`, `glow_reset` |
| `cooldown` | `cooldown_remove`, `cooldown_reset`, or it runs out |
| `waypoint` | `waypoint_remove`, `waypoint_reset` |
| `team` | `team` with an empty list |
| `server_rules` | `server_rules` with `maxBrightness = nil`, `disableChunkReload = false` |
| `packet_enrichment` | `packet_enrichment` with `enabled = false` |
| `border` | `border_remove`, `border_reset` |

`toast` and `inputbar` disappear on their own.

## Registering your own packets

Both server and client must know the type id. Annotate the record and register it once, before the first message:

```java
@NrcPacket("myplugin:party_invite")
public record PartyInvitePacket(String from, UUID partyId) implements Packet {}

PacketRegistry.register(PartyInvitePacket.class);
```

Without an argument the id is the snake_case class name minus `Packet`. Namespace custom ids to avoid collisions with future built-in packets.
