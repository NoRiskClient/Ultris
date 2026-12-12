# Protocol

## Versioning

```
API version  =  <protocol>.<major>.<minor/hotfix>
                    1     .   0   .   0
```

| Part | Changes when |
|---|---|
| protocol | The wire format or handshake changes incompatibly. Server and client must share one. |
| major | New packets or fields. Backwards compatible on the wire. |
| minor / hotfix | Nothing changes on the wire. |

Constants in `UltrisApi`:

| Constant | Value |
|---|---|
| `CHANNEL` | `ultris:nrc` |
| `PROTOCOL_VERSION` | `1` |
| `SUPPORTED_PROTOCOL_VERSIONS` | `[1]` |
| `API_VERSION` | `1.0.0` |
| `REQUEST_TIMEOUT_SECONDS` | `30` |

?> When protocol 2 appears, the server can keep `1` in `SUPPORTED_PROTOCOL_VERSIONS` and translate old packets. That layer is not built yet.

## Handshake

```mermaid
sequenceDiagram
    participant C as NoRisk Client
    participant S as Server (ultris)

    C->>S: minecraft:register  "ultris:nrc"
    S->>C: handshake { protocolVersion: 1, supportedProtocolVersions: [1], apiVersion: "1.0.0" }
    C->>S: handshake_response { protocolVersion, clientVersion, minecraftVersion, loader, nrcPlus }
    alt protocolVersion is supported
        Note over S: NrcPlayer created, getNrc futures complete
        S->>C: toast / wheel / inputbar / …
        C->>S: inputbar_response / ack / …
    else not supported
        Note over S: logs a warning, no NrcPlayer, nothing else is sent
    end
```

1. **Client registers the channel** with vanilla `minecraft:register` (`REGISTER` on 1.12 and older). Bukkit drops messages on unregistered channels, so nothing is sent before this.
2. **Server sends `handshake`** with its protocol version, every supported version and the API version.
3. **Client answers `handshake_response`** with the version it picked and its metadata. A client that supports no listed version may stay silent.
4. **Server checks** that `protocolVersion` is in `SUPPORTED_PROTOCOL_VERSIONS`.
   - Yes: the player gets an `NrcPlayer` session and packets flow both ways.
   - No: the server logs `Rejected <uuid> (client <version>): unsupported protocol <n>` and creates no session.

Packets from a player without a session are dropped. `getNrc` waits up to 10 s for the handshake, then completes empty.

## Envelope

Every message is **one MessagePack map** with three keys:

| Key | Type | Meaning |
|---|---|---|
| `type` | str | Packet type id, see [Packets](packets.md). |
| `id` | str \| nil | Request id (random UUID string). nil for fire and forget. |
| `data` | map | Packet fields, keyed by field name. |

```json
{ "type": "inputbar", "id": "0f1e2d3c-…", "data": { "header": "Team name", "placeholder": "Enter a name", "maxLength": 16 } }
```

Messages with a missing or unknown `type`, or that fail to decode, are dropped with a log warning.

### Request / response

- The server sends a packet with a non-nil `id`.
- The client answers with **any** packet that carries the **same `id`**.
- The server completes the pending `CompletableFuture` with it. A reply of the wrong class fails the future with `IllegalStateException`.
- No answer within 30 s fails it with `TimeoutException`.
- A reply whose `id` matches no pending request is dispatched as a normal packet.

### Type mapping

| Java | MessagePack |
|---|---|
| `int` / `long` | integer |
| `float` / `double` | float |
| `boolean` | bool |
| `String` | str |
| `UUID` | str (`xxxxxxxx-xxxx-xxxx-xxxx-xxxxxxxxxxxx`) |
| `enum` | str, the constant name, e.g. `"SUCCESS"` |
| `List<T>` | array |
| `Map<String, String>` | map |
| `java.awt.Color` | `{ r, g, b }`, a missing part decodes as `255` |
| record (e.g. `Coordinates`) | map, field name to value |
| `null` | nil |

Unknown keys in `data` are ignored on both sides. Missing keys fall back to `0` / `false` / nil. Unknown enum values decode as `null`. So adding a field is a **major** bump, not a protocol bump.
