# Packets

Every packet is a record in `gg.norisk.ultris.packet.s2c` or `.c2s`, annotated with `@NrcPacket`. <span class="badge s2c">S → C</span> is server to client, <span class="badge c2s">C → S</span> is client to server.

Each packet shows the `data` map of its [envelope](protocol.md#envelope) as a wire shape. Shorthand: `uuid` is a UUID string, `Color` is `{ r: int, g: int, b: int }` (a missing part decodes as `255`), `Coords` is `{ x: f64, y: f64, z: f64 }` (`Coordinates`), `Dim` is `"OVERWORLD" | "NETHER" | "END"` (`Dimension`), `T?` may be nil, `[T]` is an array.

## Lifecycle

See [Handshake](protocol.md#handshake) for the flow.

### `handshake` <span class="badge s2c">S → C</span>

`HandshakePacket`. First message, sent when the client registers the channel.

Wire: `{ protocolVersion: int, supportedProtocolVersions: [int], apiVersion: str }`. `apiVersion` is the full version, e.g. `"1.0.0"`.

### `handshake_response` <span class="badge c2s">C → S</span>

`HandshakeResponsePacket`. Client metadata, kept on `NrcPlayer.handshake()`.

Wire: `{ protocolVersion: int, clientVersion: str, minecraftVersion: str, loader: str, nrcPlus: bool }`

`protocolVersion` is the one the client picked from `supportedProtocolVersions`. `minecraftVersion` is e.g. `"1.21.11"` or `"1.8.9"`. `loader` is `"fabric"`, `"forge"`, `"neoforge"`, … `nrcPlus` is `true` for NoRisk Client+ players, `false` if the client does not send it (`NrcPlayer.hasNrcPlus()`).

### `ack` <span class="badge c2s">C → S</span>

`AckPacket`. Wire: `{}`. Generic [reply](protocol.md#request--response) to a request that has no dedicated answer.

## Messages and prompts

### `toast` <span class="badge s2c">S → C</span>

`ToastPacket`. Notification in the top right corner.

Wire: `{ header: str, content: str, playerHead: bool, progressBar: bool, playerUUID: uuid?, toastType: "INFO" | "SUCCESS" | "ERROR" }`

`playerHead` renders the head of `playerUUID` as icon. `progressBar` adds a draining bar. `toastType` picks the colour scheme.

```java
player.send(new ToastPacket("Kill", "You eliminated Steve", true, true, steveUuid, ToastType.SUCCESS));
```

### `gamemode` <span class="badge s2c">S → C</span>

`GamemodePacket`. Overrides the gamemode text the client shows (Discord rich presence, friends list, HUD). An empty string clears it.

Wire: `{ gamemode: str }`, e.g. `"Bedwars"`.

### `inputbar` <span class="badge s2c">S → C</span>

`InputbarPacket`. Opens a one line text prompt. Send it with `request(...)` to get the answer.

Wire: `{ header: str, placeholder: str, maxLength: int }`

`placeholder` is grey hint text. `maxLength` is the maximum number of characters.

```java
player.request(new InputbarPacket("Nickname", "Type here", 16), InputbarResponsePacket.class)
      .thenAccept(r -> { if (!r.canceled()) setNick(r.input()); })
      .exceptionally(t -> { /* timeout after 30 s */ return null; });
```

### `inputbar_response` <span class="badge c2s">C → S</span>

`InputbarResponsePacket`. Answer to `inputbar`, sent with the request `id`.

Wire: `{ input: str, canceled: bool }`. `canceled` is `true` when the player closed the prompt.

## Client modules and wheel

### `module_deactivate` <span class="badge s2c">S → C</span>

`ModuleDeactivatePacket`. Disables client modules while the player is on this server.

Wire: `{ modules: [Module] }`

```java
player.send(new ModuleDeactivatePacket(List.of(Module.FULL_BRIGHT, Module.ZOOM)));
```

`Module` values: `FOV_CHANGER`, `FULL_BRIGHT`, `ZOOM`, `FREE_LOOK`, `NO_FOG`, `ARROW_TRAIL`, `PACK_TWEAKS`, `ITEM_MODEL`, `AUTO_TEXT`, `ITEM_HIGHLIGHTER`, `TNT_TIMER`, `WEATHER_CHANGER`, `TIME_CHANGER`, `HEALTH_INDICATORS`, `HITBOX`, `HIT_COLOR`, `NO_HURT_CAM`, `LOW_FIRE`, `LIGHT_LEVEL`, `BLOCK_OUTLINES`, `CUSTOM_CROSSHAIR`, `SHIELD_STATUS`, `NAME_TAGS`, `WAYPOINTS`, `PINGS`, `SATURATION`, `TOGGLE_SPRINT`, `COORDINATES`, `DIRECTION_HUD`, `ARMOR_STATUS`, `POTION_STATUS`, `REACH_DISPLAY`, `COMBO_COUNTER`, `JUMP_RESET`.

### `module_activate` <span class="badge s2c">S → C</span>

`ModuleActivatePacket`. Lifts the server lock again, e.g. when a round ends. Each module goes back to the player's own setting. It is not forced on.

Wire: `{ modules: [Module] }`

```java
player.send(new ModuleActivatePacket(List.of(Module.FULL_BRIGHT, Module.ZOOM)));
```

### `wheel` <span class="badge s2c">S → C</span>

`WheelPacket`. Adds an action wheel entry. A click runs `command` as if the player typed it. An entry with the same `name` replaces the old one.

Wire: `{ name: str, command: str }`. `command` includes the slash, e.g. `"/spawn"`.

Remove: `wheel_remove { name: str }` (`WheelRemovePacket`), `wheel_reset {}` (`WheelResetPacket`) for all server entries.

## World and HUD

Every packet here has a `_remove` packet for one entry and a `_reset` packet with no fields that removes all of them.

### `marker` <span class="badge s2c">S → C</span>

`MarkerPacket`. Vanilla beacon beam in the marker colour. A marker at the same block again recolours it.

Wire: `{ coordinates: Coords, dimension: Dim, color: Color }`

```java
player.send(new MarkerPacket(new Coordinates(100.5, 64, -20.5), Dimension.OVERWORLD, new Color(85, 212, 255)));
```

Remove: `marker_remove { coordinates: Coords, dimension: Dim }` (`MarkerRemovePacket`, coordinates rounded down to the block), `marker_reset {}` (`MarkerResetPacket`).

### `waypoint` <span class="badge s2c">S → C</span>

`WaypointPacket`. Waypoint with name and distance in the client's waypoint display. Same `id` replaces it. Server waypoints are never saved on the client.

Wire: `{ id: str, name: str, coordinates: Coords, dimension: Dim, color: Color }`

Remove: `waypoint_remove { id: str }` (`WaypointRemovePacket`), `waypoint_reset {}` (`WaypointResetPacket`).

### `border` <span class="badge s2c">S → C</span>

`BorderPacket`. Coloured wall around an area, e.g. an arena. It only draws, it does not block movement. Same `id` replaces it.

Wire: `{ id: str, dimension: Dim, min: Coords, max: Coords, color: Color }`. `min` and `max` are opposite corners (lowest and highest x/z), `y` is ignored.

Remove: `border_remove { id: str }` (`BorderRemovePacket`), `border_reset {}` (`BorderResetPacket`).

### `glow` <span class="badge s2c">S → C</span>

`GlowPacket`. Outlines a player in a colour, for this client only. Sending it again changes the colour. Needs Minecraft 1.17+ on the client.

Wire: `{ player: uuid, color: Color }`

```java
player.send(new GlowPacket(enemy.getUniqueId(), new Color(255, 85, 85)));
```

Remove: `glow_remove { player: uuid }` (`GlowRemovePacket`), `glow_reset {}` (`GlowResetPacket`).

### `team` <span class="badge s2c">S → C</span>

`TeamPacket`. Replaces the player's team. Each teammate gets a coloured marker with name and distance, visible through walls. An empty list clears the team.

Wire: `{ members: [{ player: uuid, name: str, color: Color, location: Coords? }] }` (`TeamMember`)

While a teammate is loaded the marker follows them. Otherwise it stays at `location`, so resend the team to move far away teammates.

```java
player.send(new TeamPacket(List.of(new TeamMember(mate.getUniqueId(), mate.getName(), new Color(85, 170, 255), null))));
```

### `cooldown` <span class="badge s2c">S → C</span>

`CooldownPacket`. Timer in the client's Cooldowns HUD, which the player can move in the HUD editor. Same `id` restarts it.

Wire: `{ id: str, name: str, durationMillis: int, icon: str? }`. `name` is the text next to the timer. `icon` is an item id, e.g. `"minecraft:ender_pearl"`.

```java
player.send(new CooldownPacket("pearl", "Ender Pearl", 15_000, "minecraft:ender_pearl"));
```

Remove: `cooldown_remove { id: str }` (`CooldownRemovePacket`), `cooldown_reset {}` (`CooldownResetPacket`), or it runs out.

## NPCs

The NPC is any player entity the client sees, e.g. a Citizens or FancyNpcs fake player.

### `npc_cosmetics` <span class="badge s2c">S → C</span>

`NpcCosmeticsPacket`. Dresses an NPC in NoRisk cosmetics. The list replaces the whole outfit, an empty list clears it.

Wire: `{ npc: uuid, cosmetics: [uuid] }`. `cosmetics` are ids from the NoRisk shop catalog.

```java
player.send(new NpcCosmeticsPacket(npcUuid, List.of(capeId, hatId)));
```

### `npc_emote` <span class="badge s2c">S → C</span>

`NpcEmotePacket`. Starts or stops a NoRisk emote on an NPC. The NPC must be loaded on the client.

Wire: `{ npc: uuid, emote: str, playing: bool }`. `emote` is an asset id, e.g. `"cow"`. `playing: false` stops it.

```java
player.send(new NpcEmotePacket(npcUuid, "cow", true));
```

## Screens

Dialogs the client draws itself. Elements stack top to bottom and are centered, so the layout works on every GUI scale and Minecraft version.

### `screen` <span class="badge s2c">S → C</span>

`ScreenPacket`. Opens a screen. Build it with `ScreenPacket.builder(id)`. A screen with the id of the open one replaces it.

Wire: `{ id: str, title: str, elements: [UiElement], pages: [{ id, title, elements }], width: int, anchor: ScreenAnchor?, gap: int }`

| Field | Meaning |
|---|---|
| `id` | Echoed in every `screen_action`. |
| `elements` | Elements of a screen without pages. |
| `pages` | `UiPage`s shown as tabs, the first opens first. Empty for a single page. The client switches pages itself and keeps every value the player entered. |
| `width` | Dialog width in GUI pixels, `160` to `400`. `0` means `220`. Narrow windows shrink it. |
| `anchor` | `CENTER`, `TOP`, `BOTTOM`, `LEFT`, `RIGHT`, `TOP_LEFT`, `TOP_RIGHT`, `BOTTOM_LEFT`, `BOTTOM_RIGHT`. nil means `CENTER`. |
| `gap` | Space between elements in GUI pixels. `0` means `4`. |

The dialog is never wider than the window. Content taller than the window scrolls.

```java
player.send(ScreenPacket.builder("shop")
        .title("Shop")
        .width(300)
        .anchor(ScreenAnchor.RIGHT)
        .page("items", "Items", page -> page
                .row(row -> row.item("minecraft:diamond").text("Diamond").button("buy_diamond", "Buy", "50 coins"))
                .slider("amount", "Amount", 1, 64, 1, 1)
                .dropdown("payment", List.of("Coins", "Gems"), "Coins")
                .checkbox("gift", "Gift wrap", false)
                .progress(0.4, "Daily limit")
                .navigate("Settings", "settings").align(UiAlign.RIGHT).fixedWidth(80))
        .page("settings", "Settings", page -> page
                .input("nick", "Nickname", 16)
                .navigate("Back", "items"))
        .build());
```

#### Builder

`ScreenPacket.builder(id)` has `title(text)`, `width(pixels)`, `anchor(ScreenAnchor)`, `gap(pixels)`, `page(id, title, page -> ...)` and `build()`. These element methods work on the screen, on a page and in a row. The last column is the value in `screen_action.inputs`.

| Method | Element | Input value |
|---|---|---|
| `text(text)`, `text(text, color)` | Text line. | |
| `button(id, label)`, `button(id, label, tooltip)` | Sends `screen_action` with this `id`. | |
| `navigate(label, pageId)` | Switches page on the client, sends nothing. | |
| `input(id, placeholder, maxLength)`, `input(..., value)` | Text field. | the text |
| `checkbox(id, label, checked)` | Checkbox. | `"true"` / `"false"` |
| `slider(id, label, min, max, step, value)` | Slider with number field. `value` is clamped to the range. | the number, no decimals for a whole `step` |
| `dropdown(id, options, selected)` | Dropdown. | the selected option |
| `image(url, width, height)` | WebP image, see [Details](packets.md#screen-details). | |
| `item(itemId)`, `item(itemId, tooltip)` | Item icon, e.g. `"minecraft:diamond"`. | |
| `progress(fraction, label)`, `progress(..., color)` | Progress bar, `fraction` clamped to `0`–`1`. | |
| `divider()`, `divider(label)` | Line, optional label. | |
| `spacer(height)` | Empty space, up to 40 pixels. | |
| `row(row -> ...)`, `row(align, gap, row -> ...)` | Elements side by side. | |

Layout methods change the element added right before them:

| Method | Effect |
|---|---|
| `align(UiAlign.LEFT \| CENTER \| RIGHT)` | Horizontal position. Text lines also align their wrapped text. |
| `fixedWidth(width)` | Width in GUI pixels for buttons, inputs, sliders, dropdowns, images and progress bars. |
| `tooltip(text)` | Text shown on hover. |

The builder throws for duplicate element ids (unique across the whole screen) or page ids, `navigate` targets that are no page, dropdowns without options or whose `selected` is not an option, sliders with `min >= max`, image URLs not starting with `https://`, screens that mix pages with loose elements, and layout methods called before any element.

### `screen_close` <span class="badge s2c">S → C</span>

`ScreenClosePacket`. Closes the screen with this id. Ignored if it is not open.

Wire: `{ id: str }`

### `screen_action` <span class="badge c2s">C → S</span>

`ScreenActionPacket`. The player clicked a button or closed the screen. After a click the screen stays open until the server sends `screen_close` or a new `screen`. `navigate` buttons send nothing.

Wire: `{ screen: str, element: str?, inputs: { str: str }, closed: bool, page: str? }`

`element` is the clicked button id, nil when closed. `inputs` holds the value of every input, checkbox, slider and dropdown on every page, keyed by element id. `page` is the page the player was on, nil without pages.

```java
api.on(ScreenActionPacket.class, (player, action) -> {
    if ("shop".equals(action.screen()) && "buy_diamond".equals(action.element())) {
        buy(player, Integer.parseInt(action.inputs().get("amount")), action.inputs().get("payment"));
        player.send(new ScreenClosePacket("shop"));
    }
});
```

### Screen details

**Images.** `IMAGE` URLs must use `https` and point to a WebP file of at most 2 MB. The client checks the file header. It shows nothing for other files, for hosts that are an IP address or `localhost`, and while the image loads. The client fetches the URL itself, so the image host sees the player's IP address.

**`UiElement` on the wire.** `{ id: str?, type, text: str?, color: Color?, maxLength: int, width: int, height: int, value: str?, options: [str], min: f64, max: f64, step: f64, target: str?, tooltip: str?, children: [UiElement], align: UiAlign?, gap: int }`

- `type`: `TEXT`, `BUTTON`, `INPUT`, `IMAGE`, `CHECKBOX`, `SLIDER`, `DROPDOWN`, `ITEM`, `PROGRESS`, `DIVIDER`, `SPACER`, `ROW`. Clients skip elements with an unknown or nil `type`.
- `id` is nil for elements without interaction. `text` holds the label, placeholder, item id or image URL. `value` is the initial value, `0..1` for progress bars.
- `target` is the page a `navigate` button opens. `children` are the elements of a `ROW`, `gap` their spacing.
- Defaults: `step` `0` is continuous, `width` `0` is full width, nil `align` is `CENTER`, `gap` `0` is the default spacing.

## Rules and anticheat

### `server_rules` <span class="badge s2c">S → C</span>

`ServerRulesPacket`. Rules the client enforces on this server.

Wire: `{ maxBrightness: f64?, disableChunkReload: bool }`

`maxBrightness` is the highest gamma, `1.0` is vanilla "Bright". It also caps the client's fullbright. nil leaves it alone. `disableChunkReload` blocks F3+A.

```java
player.send(new ServerRulesPacket(1.0, true));
```

### `packet_enrichment` <span class="badge s2c">S → C</span>

`PacketEnrichmentPacket`. Turns `player_action` reports on or off for this player. Off by default.

Wire: `{ enabled: bool }`

### `player_action` <span class="badge c2s">C → S</span>

`PlayerActionPacket`. Sent while `packet_enrichment` is on: on every attack, and when the chat or an inventory opens or closes. Carries the player's state at that moment.

Wire: `{ action: PlayerAction, target: uuid?, reach: f64, position: Coords, yaw: f32, pitch: f32, sneaking: bool, sprinting: bool }`

`action` is `ATTACK`, `CHAT_OPEN`, `CHAT_CLOSE`, `INVENTORY_OPEN` or `INVENTORY_CLOSE`. For `ATTACK`, `target` is the attacked entity and `reach` the eye to hit point distance, otherwise nil and `0`. `yaw` and `pitch` are in degrees.

```java
player.send(new PacketEnrichmentPacket(true));
api.on(PlayerActionPacket.class, (nrc, action) -> {
    if (action.action() == PlayerAction.ATTACK && action.reach() > 3.1) {
        flag(nrc, "reach " + action.reach());
    }
});
```

### `installed_mods` <span class="badge s2c">S → C</span>

`InstalledModsPacket`. Asks for every mod the client has loaded. Wire: `{}`. Always sent as a request. `NrcPlayer.mods()` sends it and returns a `CompletableFuture<List<InstalledMod>>`. It fails after 30 s.

```java
nrc.mods().thenAccept(mods -> {
    if (mods.stream().anyMatch(mod -> FORBIDDEN.contains(mod.id()))) {
        Bukkit.getScheduler().runTask(plugin, () -> nrc.player().kickPlayer("Forbidden mod"));
    }
});
```

### `installed_mods_response` <span class="badge c2s">C → S</span>

`InstalledModsResponsePacket`. The answer, sent with the request `id`.

Wire: `{ mods: [{ id: str, name: str, version: str, type: "INTERNAL" | "EXTERNAL" }] }` (`InstalledMod`)

`INTERNAL` is bundled with the NoRisk Client, `EXTERNAL` was added by the player. An unknown `type` from a newer client decodes as `null`.

?> Proxies or standalone anticheats can depend on `ultris-core` only and call `PacketCodec.decode(bytes)` on raw `ultris:nrc` messages.

## Removing things

Everything a server adds is dropped when the player leaves. To undo it earlier:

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

Server and client must both know the type id. Annotate the record and register it once, before the first message:

```java
@NrcPacket("myplugin:party_invite")
public record PartyInvitePacket(String from, UUID partyId) implements Packet {}

PacketRegistry.register(PartyInvitePacket.class);
```

Without an argument the id is the snake_case class name minus `Packet` (`ModuleDeactivatePacket` → `module_deactivate`). Namespace custom ids so they never collide with future built-in packets. Registering a second class under a taken id throws.
