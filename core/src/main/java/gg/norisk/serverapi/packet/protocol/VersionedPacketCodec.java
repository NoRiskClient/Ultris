package gg.norisk.serverapi.packet.protocol;

import gg.norisk.serverapi.packet.Packet;
import gg.norisk.serverapi.packet.PacketCodec;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.Accessors;

import java.io.IOException;

@Getter
@Accessors(fluent = true)
@RequiredArgsConstructor
public final class VersionedPacketCodec {

    private final ProtocolVersion version;

    public byte[] encode(String requestId, Packet packet) {
        return PacketCodec.encode(requestId, packet, version);
    }

    public PacketCodec.Envelope decode(byte[] data) throws IOException {
        return PacketCodec.decode(data, version);
    }
}
