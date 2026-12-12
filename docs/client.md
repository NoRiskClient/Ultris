# Implementing a Client

Checklist for any client that wants to speak the protocol. The reference is the NoRisk Client repository: protocol, codec, handshake and transports in `compat/src/main/kotlin/gg/norisk/compat/serverapi`, feature handlers in `client/src/main/kotlin/gg/norisk/client/v2/serverapi`.

1. **Register `ultris:nrc`** via `minecraft:register` (`REGISTER` on 1.12 and older) right after login. Nothing happens before that.
2. **Wait for `handshake`.** Pick the highest version in `supportedProtocolVersions` that you implement.
3. **Reply `handshake_response`** with that `protocolVersion`, `clientVersion`, `minecraftVersion`, `loader` and `nrcPlus`. If you implement no listed version, stay silent. The server rejects unsupported versions without a reply.
4. **Handle packets.** Decode the [envelope](protocol.md#envelope), switch on `type`, ignore unknown types and keys.
5. **Answer requests.** A non-nil envelope `id` is a request. Reply with the same `id`: `inputbar_response` for `inputbar`, `installed_mods_response` (every loaded mod) for `installed_mods`, `ack` for anything else.
6. **Render `screen`** natively. Send `screen_action` on button clicks and on close. Close it on `screen_close`.
7. **Draw the feature packets** (`glow`, `cooldown`, `waypoint`, `team`, `border`, …) and enforce `server_rules`.
8. **Send `player_action`** only after `packet_enrichment` turned it on.
9. **Drop everything** the server added when the player leaves.

Field names on the wire are the Java record component names in [Packets](packets.md). Any MessagePack library works.

## Kotlin sketch

```kotlin
@Serializable
data class Envelope(val type: String, val id: String? = null, val data: JsonObject)

@Serializable
data class HandshakeResponse(
    val protocolVersion: Int,
    val clientVersion: String,
    val minecraftVersion: String,
    val loader: String,
    val nrcPlus: Boolean,
)

fun onHandshake(envelope: Envelope) {
    val supported = envelope.data["supportedProtocolVersions"]!!.jsonArray.map { it.jsonPrimitive.int }
    val chosen = supported.filter { it in IMPLEMENTED }.maxOrNull() ?: return
    send("handshake_response", null, HandshakeResponse(chosen, NRC_VERSION, MC_VERSION, LOADER, NRC_PLUS))
}
```

## Details: wire example

`handshake` as the server sends it, MessagePack hex dump:

```
83                       map(3)
  a4 74 79 70 65         "type"
  a9 68 61 6e 64 73 68 61 6b 65   "handshake"
  a2 69 64               "id"
  c0                     nil
  a4 64 61 74 61         "data"
  83                     map(3)
    af 70 72 6f 74 6f 63 6f 6c 56 65 72 73 69 6f 6e  "protocolVersion"
    01                                              1
    b9 73 75 70 70 6f 72 74 65 64 50 72 6f 74 6f 63 6f 6c 56 65 72 73 69 6f 6e 73  "supportedProtocolVersions"
    91 01                                           [1]
    aa 61 70 69 56 65 72 73 69 6f 6e                "apiVersion"
    a5 31 2e 30 2e 30                               "1.0.0"
```
