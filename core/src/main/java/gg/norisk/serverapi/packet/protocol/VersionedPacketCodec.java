package gg.norisk.serverapi.packet.protocol;

import gg.norisk.serverapi.packet.Packet;
import gg.norisk.serverapi.packet.PacketCodec;

import java.io.IOException;

public final class VersionedPacketCodec {

    private final ProtocolVersion version;

    public VersionedPacketCodec(ProtocolVersion version) {
        this.version = version;
    }

    public ProtocolVersion version() {
        return version;
    }

    public byte[] encode(String requestId, Packet packet) {
        return PacketCodec.encode(requestId, packet, version);
    }

    public PacketCodec.Envelope decode(byte[] data) throws IOException {
        return PacketCodec.decode(data, version);
    }
}
