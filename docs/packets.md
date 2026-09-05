# Packets

Direction legend: <span class="badge s2c">S → C</span> server to client, <span class="badge c2s">C → S</span> client to server.

All Java classes live in `gg.norisk.serverapi.packet.s2c` / `.c2s` / `.model` and are plain records. The `type` column is the wire id in the [envelope](protocol.md#envelope).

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

### `outdated_protocol` <span class="badge s2c">S → C</span>

`OutdatedProtocolPacket`: sent instead of accepting the handshake. The client should show `message` to the player.

| Field | Type | Description |
|---|---|---|
| `clientProtocolVersion` | int | What the client offered. |
| `serverProtocolVersion` | int | What the server runs. |
| `supportedProtocolVersions` | int[] | What the server would accept. |
| `message` | str | Human readable explanation. |

### `ack` <span class="badge c2s">C → S</span>

`AckPacket`: empty. Generic acknowledgement a client may send as a [response](protocol.md#request--response) to a request that has no dedicated answer.

## Features

### `toast` <span class="badge s2c">S → C</span>

`ToastPacket`: notification in the top right corner.

| Field | Type | Description |
|---|---|---|
| `progressBar` | bool | Show a draining progress bar. |
| `header` | str | Title line. |
| `content` | str | Body line. |
| `playerHead` | bool | Render a player head icon. |
| `playerUUID` | str (UUID) | Whose head, may be nil. |
| `toastType` | `INFO` \| `SUCCESS` \| `ERROR` | Colour scheme. |

```java
player.send(new ToastPacket(true, "Kill", "You eliminated Steve", true, steveUuid, ToastType.SUCCESS));
```

### `gamemode` <span class="badge s2c">S → C</span>

`GamemodePacket`: overrides the gamemode text the client displays (Discord RPC, HUD).

| Field | Type |
|---|---|
| `gamemode` | str |

### `module_deactivate` <span class="badge s2c">S → C</span>

`ModuleDeactivatePacket`: disables client modules while on this server.

| Field | Type |
|---|---|
| `modules` | `Module[]` |

`Module` constants: `FOV_CHANGER`, `FULL_BRIGHT`, `ZOOM`, `FREE_LOOK`, `NO_FOG`, `ARROW_TRAIL`, `PACK_TWEAKS`, `ITEM_MODEL`, `AUTO_TEXT`, `ITEM_HIGHLIGHTER`, `TNT_TIMER`, `WEATHER_CHANGER`, `TIME_CHANGER`.

```java
player.send(new ModuleDeactivatePacket(List.of(Module.FULL_BRIGHT, Module.ZOOM)));
```

### `wheel` <span class="badge s2c">S → C</span>

`WheelPacket`: adds an entry to the client's action wheel that runs a command.

| Field | Type | Description |
|---|---|---|
| `name` | str | Label shown on the wheel. |
| `command` | str | Command executed on click, e.g. `"/spawn"`. |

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

### `beacon_beam` <span class="badge s2c">S → C</span>

`BeaconBeamPacket`: renders a coloured beacon beam at a position in a dimension.

| Field | Type |
|---|---|
| `xyz` | `{ x: f64, y: f64, z: f64 }` |
| `dimension` | `OVERWORLD` \| `NETHER` \| `END` |
| `color` | `{ r: int, g: int, b: int }` |

## Registering your own packets

Both server and client must know the type id. Register once, before the first message:

```java
public record PartyInvitePacket(String from, UUID partyId) implements Packet {}

PacketRegistry.register("myplugin:party_invite", PartyInvitePacket.class);
```

Namespace custom ids to avoid collisions with future built-in packets.
