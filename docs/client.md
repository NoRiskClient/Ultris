# Implementing a Client

Checklist for the client side (NoRisk Client or any mod that wants to speak the protocol). The reference implementation lives in the NoRisk Client repository under `compat/src/main/kotlin/gg/norisk/compat/serverapi` (protocol, MessagePack codec, handshake, transport per Minecraft version) with the feature handlers in `client/src/main/kotlin/gg/norisk/client/v2/serverapi`.

1. **Register the channel** `ultris:nrc` via `minecraft:register` (`REGISTER` on 1.12 and older) right after login. Nothing happens until you do.
2. **Wait for `handshake`.** Read `supportedProtocolVersions`. Pick the highest one you implement.
3. **Reply with `handshake_response`.** `protocolVersion` = the one you picked, plus `clientVersion`, `minecraftVersion`, `loader`. If you implement none of the listed versions, stay silent or reply anyway and show the `outdated_protocol` message the server sends back.
4. **Handle `outdated_protocol`.** Show `message` to the player, stop processing the channel for this session.
5. **Handle packets.** Decode the envelope, switch on `type`, ignore unknown types and unknown keys.
6. **Answer requests.** If the envelope `id` is non-nil, send your reply with the **same** `id`. For `inputbar` the reply is `inputbar_response`. For anything without a dedicated answer send `ack`.
7. **Answer `installed_mods`** with `installed_mods_response` listing every loaded mod, echoing the request `id`.
8. **Render `screen`** as a native screen, send `screen_action` on button clicks and on close, close it on `screen_close`.
9. **Send `nrcPlus`** in `handshake_response`.
10. **Draw the feature packets** (`glow`, `cooldown`, `waypoint`, `team`, `border`), enforce `server_rules`, and send `player_action` only after `packet_enrichment` turned it on. Drop all of them when the player leaves.

## Kotlin sketch (kotlinx-serialization + msgpack)

```kotlin
@Serializable
data class Envelope(val type: String, val id: String? = null, val data: JsonObject)

@Serializable
data class HandshakeResponse(
    val protocolVersion: Int,
    val clientVersion: String,
    val minecraftVersion: String,
    val loader: String,
)

fun onHandshake(envelope: Envelope) {
    val supported = envelope.data["supportedProtocolVersions"]!!.jsonArray.map { it.jsonPrimitive.int }
    val chosen = supported.filter { it in IMPLEMENTED }.maxOrNull() ?: return
    send("handshake_response", null, HandshakeResponse(chosen, NRC_VERSION, MC_VERSION, LOADER))
}
```

Any MessagePack library works, the envelope is a plain map. Field names are exactly the Java record component names listed in [Packets](packets.md).

## Wire example

`handshake` as the server sends it, hex dump of the MessagePack:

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
