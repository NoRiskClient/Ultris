# Protocol

## Versioning

```
API version  =  <protocol>.<major>.<minor/hotfix>
                    1     .   0   .   0
```

- **Protocol version** changes when the wire format or handshake changes incompatibly. Server and client must share one.
- **Major**: new packets or fields, backwards compatible on the wire.
- **Minor / hotfix**: no wire change.

Constants live in `NoRiskServerApi`:

| Constant | Value |
|---|---|
| `CHANNEL` | `nrc:server_api` |
| `PROTOCOL_VERSION` | `1` |
| `SUPPORTED_PROTOCOL_VERSIONS` | `[1]` |
| `API_VERSION` | `1.0.0` |
| `REQUEST_TIMEOUT_SECONDS` | `30` |

?> **Future:** when protocol 2 appears the server can keep `1` in `SUPPORTED_PROTOCOL_VERSIONS` and translate old packets in a translation layer. Not built yet, not needed yet.

## Handshake

```mermaid
sequenceDiagram
    participant C as NoRisk Client
    participant S as Server (nrc-server-api)

    C->>S: minecraft:register  "nrc:server_api"
    Note over S: channel registered → start handshake
    S->>C: handshake { protocolVersion: 1, supportedProtocolVersions: [1], apiVersion: "1.0.0" }
    alt client supports a listed protocol version
        C->>S: handshake_response { protocolVersion: 1, clientVersion, minecraftVersion, loader }
        Note over S: protocol supported → NrcPlayer created, onJoin fires
        S->>C: toast / wheel / inputbar / … (custom packets)
        C->>S: inputbar_response / ack / …
    else client protocol not supported
        C->>S: handshake_response { protocolVersion: 7, … }
        S->>C: outdated_protocol { clientProtocolVersion: 7, serverProtocolVersion: 1, supportedProtocolVersions: [1], message }
        Note over S,C: finished, no NrcPlayer, nothing else is sent
    end
```

1. **Client registers the channel.** Vanilla `minecraft:register` (or `REGISTER` on 1.12-) carrying `nrc:server_api`. Platforms fire an event for this; Bukkit would otherwise silently drop messages on unregistered channels.
2. **Server sends `handshake`** with its active protocol version, every supported version and the API version. Nothing is sent before this.
3. **Client answers `handshake_response`** with the protocol version it chose plus metadata. If the client cannot speak any listed version it may simply stay silent.
4. **Server checks** `protocolVersion ∈ SUPPORTED_PROTOCOL_VERSIONS`.
   - **yes** → player is registered, `onJoin` handlers fire, custom packets flow both ways.
   - **no** → server sends `outdated_protocol` with a human readable `message`, logs a warning, and ignores the player from then on.

Packets from a player that has not completed the handshake are dropped.

## Envelope

Every message on the channel is **one MessagePack map** with three keys:

| Key | Type | Description |
|---|---|---|
| `type` | `str` | Packet type id, see [Packets](packets.md). |
| `id` | `str` \| `nil` | Request id (random UUID string). `nil` for fire-and-forget. |
| `data` | `map` | The packet fields, keyed by field name. |

```json
{ "type": "inputbar", "id": "0f1e2d3c-…", "data": { "header": "Team name", "placeholder": "Enter a name", "maxLength": 16 } }
```

### Request / response

- Server sends a packet with a non-nil `id`.
- Client answers with **any** packet carrying the **same `id`**.
- Server completes the pending `CompletableFuture` with it. If the answer is not of the expected class the future fails with `IllegalStateException`.
- Unanswered requests time out after 30 s (`TimeoutException`).
- A response whose `id` matches nothing is dispatched as a normal event.

### Type mapping

| Java | MessagePack |
|---|---|
| `int` / `long` | integer |
| `double` | float 64 |
| `boolean` | bool |
| `String` | str |
| `UUID` | str (`xxxxxxxx-xxxx-xxxx-xxxx-xxxxxxxxxxxx`) |
| `enum` | str (constant name, e.g. `"SUCCESS"`) |
| `List<T>` | array |
| record / object | map (field name → value) |
| `null` | nil |

Unknown keys in `data` are ignored on both sides, missing keys fall back to `0` / `false` / `nil`. Adding a field is therefore a **major**, not a protocol bump.
